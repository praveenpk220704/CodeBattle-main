import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

function HomePage() {
  const navigate = useNavigate();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const handleLogin = () => {
    const storedUser = JSON.parse(localStorage.getItem("user"));

    if (!username || !password) {
      alert("Please enter Username and Password!");
      return;
    }

    if (
      storedUser &&
      storedUser.username === username &&
      storedUser.password === password
    ) {
      navigate("/dashboard");
    } else {
      alert("Invalid Credentials!");
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-[#0a1a3f] to-[#0c245a] text-white flex justify-center items-center">
      
      <div className="w-full max-w-md bg-[#0f2b63] p-8 rounded-xl shadow-2xl">

        <h2 className="text-3xl font-bold text-center mb-6">
          CODE BATTLE Login
        </h2>

        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          className="w-full mb-4 px-4 py-2 rounded-md bg-[#1c3c7a] text-white"
        />

        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          className="w-full mb-6 px-4 py-2 rounded-md bg-[#1c3c7a] text-white"
        />

        <button
          onClick={handleLogin}
          className="w-full bg-blue-600 hover:bg-blue-700 py-2 rounded-md font-bold mb-4"
        >
          Login
        </button>

        <button
          onClick={() => navigate("/register")}
          className="w-full bg-green-600 hover:bg-green-700 py-2 rounded-md font-bold"
        >
          Register
        </button>

      </div>
    </div>
  );
}

export default HomePage;