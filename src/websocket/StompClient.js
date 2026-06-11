import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

class WebSocketService {
    constructor() {
        this.client = null;
        this.pendingSubscriptions = [];
        this.isConnecting = false;
        this.pendingConnectCallbacks = [];
    }

    connect(onConnected, onError) {
        if (this.client && this.client.connected) {
            onConnected();
            return;
        }

        // If already in the middle of connecting, queue the callback
        if (this.isConnecting) {
            if (onConnected) this.pendingConnectCallbacks.push(onConnected);
            return;
        }

        this.isConnecting = true;

        const socket = new SockJS('http://localhost:8081/ws');
        const token = localStorage.getItem('token');
        
        this.client = new Client({
            webSocketFactory: () => socket,
            connectHeaders: token ? {
                Authorization: `Bearer ${token}`
            } : {},
            reconnectDelay: 5000,
            onConnect: () => {
                console.log('Connected to WebSocket');
                this.isConnecting = false;
                // Replay any subscriptions that were queued before connection
                this.pendingSubscriptions.forEach(({ topic, callback }) => {
                    this.client.subscribe(topic, (message) => {
                        try {
                            callback(JSON.parse(message.body));
                        } catch (e) {
                            callback(message.body);
                        }
                    });
                });
                this.pendingSubscriptions = [];
                // Fire all pending connect callbacks
                if (onConnected) onConnected();
                this.pendingConnectCallbacks.forEach(cb => cb());
                this.pendingConnectCallbacks = [];
            },
            onStompError: (frame) => {
                console.error('Broker reported error: ' + frame.headers['message']);
                console.error('Additional details: ' + frame.body);
                if (onError) onError(frame);
            }
        });

        this.client.activate();
    }

    subscribe(topic, callback) {
        if (this.client && this.client.connected) {
            return this.client.subscribe(topic, (message) => {
                try {
                    callback(JSON.parse(message.body));
                } catch (e) {
                    callback(message.body);
                }
            });
        } else {
            // Queue the subscription to be replayed once connected
            console.warn('WebSocket not connected yet, queuing subscription for:', topic);
            this.pendingSubscriptions.push({ topic, callback });
        }
    }

    sendMessage(destination, body) {
        if (this.client && this.client.connected) {
            this.client.publish({
                destination,
                body: JSON.stringify(body)
            });
        }
    }

    disconnect() {
        if (this.client) {
            this.client.deactivate();
        }
    }
}

export default new WebSocketService();
