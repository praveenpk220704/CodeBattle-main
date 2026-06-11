import React, { useState } from "react";

function BattlePage() {
  const [battleStarted, setBattleStarted] = useState(false);
  const [battleFinished, setBattleFinished] = useState(false);
  const [winner, setWinner] = useState("");

  const startBattle = () => {
    setBattleStarted(true);

    // Simulate battle result after 5 seconds
    setTimeout(() => {
      const result = Math.random() > 0.5 ? "You" : "Opponent";
      setWinner(result);
      setBattleFinished(true);
    }, 5000);
  };

  const resetBattle = () => {
    setBattleStarted(false);
    setBattleFinished(false);
    setWinner("");
  };

  return (
    <div className="min-h-screen bg-gradient-to-b from-[#0a1a3f] to-[#0c245a] text-white flex flex-col items-center justify-center px-6">

      {/* BEFORE BATTLE */}
      {!battleStarted && (
        <div className="bg-[#0f2b63] p-10 rounded-xl shadow-2xl text-center w-full max-w-2xl border border-purple-500/40">
          <h2 className="text-3xl font-bold mb-6">⚔ Battle Arena</h2>

          <p className="mb-4 text-lg">You vs Opponent</p>
          <p className="mb-6 text-orange-400">Battle Type: DSA</p>

          <button
            onClick={startBattle}
            className="bg-orange-600 hover:bg-orange-700 px-8 py-3 rounded-md text-lg font-bold"
          >
            Start Battle 🔥
          </button>
        </div>
      )}

      {/* DURING BATTLE */}
      {battleStarted && !battleFinished && (
        <div className="bg-[#0f2b63] p-10 rounded-xl shadow-2xl text-center w-full max-w-2xl border border-purple-500/40">
          <h2 className="text-3xl font-bold mb-6">⚡ Battle in Progress...</h2>

          <div className="animate-pulse text-xl text-yellow-400">
            Solving Coding Problem...
          </div>

          <p className="mt-6 text-gray-300">
            Please wait while the battle completes.
          </p>
        </div>
      )}

      {/* AFTER BATTLE */}
      {battleFinished && (
        <div className="bg-[#0f2b63] p-10 rounded-xl shadow-2xl text-center w-full max-w-2xl border border-purple-500/40">
          <h2 className="text-3xl font-bold mb-6">🏆 Battle Result</h2>

          {winner === "You" ? (
            <div>
              <h3 className="text-2xl text-green-400 font-bold mb-4">
                🎉 You Won the Battle!
              </h3>
              <p className="text-gray-300 mb-6">
                Congratulations! You defeated your opponent.
              </p>
            </div>
          ) : (
            <div>
              <h3 className="text-2xl text-red-400 font-bold mb-4">
                ❌ You Lost the Battle
              </h3>
              <p className="text-gray-300 mb-6">
                Better luck next time! Keep practicing.
              </p>
            </div>
          )}

          <button
            onClick={resetBattle}
            className="bg-blue-600 hover:bg-blue-700 px-6 py-2 rounded-md font-semibold"
          >
            Back to Dashboard
          </button>
        </div>
      )}
    </div>
  );
}

export default BattlePage;