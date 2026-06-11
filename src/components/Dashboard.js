import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

function Dashboard() {
  const navigate = useNavigate();

  const [search, setSearch] = useState("");
  const [selectedOpponent, setSelectedOpponent] = useState("");
  const [battleType, setBattleType] = useState("DSA");

  // Dummy opponent list (later from backend)
  const opponents = [
    "CoderKing",
    "AlgoMaster",
    "SQLWarrior",
    "JavaNinja",
    "FrontendPro"
  ];

  const filteredOpponents = opponents.filter((opponent) =>
    opponent.toLowerCase().includes(search.toLowerCase())
  );

  const handleChallenge = () => {
    if (!selectedOpponent) {
      alert("Please select an opponent!");
      return;
    }

    navigate("/battle", {
      state: {
        opponent: selectedOpponent,
        type: battleType
      }
    });
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-[#0a1a3f] to-[#0c245a] text-white p-8">

      {/* HEADER */}
      <div className="flex justify-between items-center mb-10">
        <h1 className="text-3xl font-bold">
          Welcome to <span className="text-orange-400">Code Battle Arena</span>
        </h1>

        <button
          onClick={() => navigate("/")}
          className="bg-blue-700 hover:bg-blue-600 px-4 py-2 rounded-md"
        >
          Logout
        </button>
      </div>

      <div className="grid md:grid-cols-2 gap-10">

        {/* LEFT SIDE - OPPONENT SEARCH */}
        <div className="bg-[#0f2b63] p-6 rounded-xl border border-purple-500/40 shadow-xl">
          <h2 className="text-xl font-semibold mb-4">🔍 Search Opponent</h2>

          <input
            type="text"
            placeholder="Search username..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full mb-6 px-4 py-2 rounded-md bg-[#1c3c7a] text-white placeholder-gray-300 focus:outline-none"
          />

          <div className="space-y-3 max-h-64 overflow-y-auto">
            {filteredOpponents.map((opponent, index) => (
              <div
                key={index}
                onClick={() => setSelectedOpponent(opponent)}
                className={`p-3 rounded-md cursor-pointer ${
                  selectedOpponent === opponent
                    ? "bg-orange-600"
                    : "bg-[#1c3c7a] hover:bg-blue-700"
                }`}
              >
                {opponent}
              </div>
            ))}
          </div>
        </div>

        {/* RIGHT SIDE - BATTLE TYPE */}
        <div className="bg-[#0f2b63] p-6 rounded-xl border border-purple-500/40 shadow-xl">
          <h2 className="text-xl font-semibold mb-6">⚔ Choose Battle Type</h2>

          <div className="space-y-4">

            {["DSA", "SQL", "Java", "Frontend"].map((type) => (
              <div
                key={type}
                onClick={() => setBattleType(type)}
                className={`p-4 rounded-md cursor-pointer ${
                  battleType === type
                    ? "bg-orange-600"
                    : "bg-[#1c3c7a] hover:bg-blue-700"
                }`}
              >
                {type} Battle
              </div>
            ))}

          </div>

          {/* SELECTED INFO */}
          <div className="mt-8 p-4 bg-[#1c3c7a] rounded-md">
            <p className="mb-2">
              <span className="text-gray-300">Opponent:</span>{" "}
              <span className="text-orange-400 font-semibold">
                {selectedOpponent || "Not Selected"}
              </span>
            </p>

            <p>
              <span className="text-gray-300">Battle Type:</span>{" "}
              <span className="text-orange-400 font-semibold">
                {battleType}
              </span>
            </p>
          </div>

          {/* CHALLENGE BUTTON */}
          <button
            onClick={handleChallenge}
            className="w-full mt-6 bg-orange-600 hover:bg-orange-700 py-3 rounded-md font-bold text-lg"
          >
            Challenge ⚔
          </button>
        </div>

      </div>
    </div>
  );
}

export default Dashboard;