import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

function RegisterPage() {
  const navigate = useNavigate();

  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const handleRegister = () => {
    if (!username || !email || !password) {
      alert("Please fill all fields!");
      return;
    }

    const userData = {
      username,
      email,
      password,
    };

    localStorage.setItem("user", JSON.stringify(userData));

    alert("Registration Successful!");
    navigate("/");
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-[#0a1a3f] to-[#0c245a] flex justify-center items-center text-white">

      <div className="w-full max-w-md bg-[#0f2b63] p-8 rounded-xl shadow-2xl">

        <h2 className="text-3xl font-bold text-center mb-6">
          Create Account
        </h2>

        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          className="w-full mb-4 px-4 py-2 rounded-md bg-[#1c3c7a] text-white"
        />

        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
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
          onClick={handleRegister}
          className="w-full bg-orange-600 hover:bg-orange-700 py-2 rounded-md font-bold"
        >
          Register
        </button>

      </div>
    </div>
  );
}

export default RegisterPage;