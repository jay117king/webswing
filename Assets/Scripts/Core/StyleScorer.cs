using UnityEngine;

namespace WebSwing.Core
{
    public class StyleScorer : MonoBehaviour
    {
        public static StyleScorer Instance { get; private set; }

        public float Score { get; private set; }
        public int Chain { get; private set; }
        public float Multiplier { get; private set; } = 1f;

        [SerializeField] private float chainTimeout = 3f;
        private float chainTimer;

        private void Awake()
        {
            if (Instance != null && Instance != this)
            {
                Destroy(gameObject);
                return;
            }
            Instance = this;
        }

        private void Update()
        {
            if (chainTimer <= 0f) return;

            chainTimer -= Time.deltaTime;

            if (chainTimer <= 0f)
            {
                ResetChain();
            }
        }

        public void AddScore(float baseScore, string reason = "")
        {
            Chain++;
            chainTimer = chainTimeout;
            Multiplier = 1f + Chain * 0.1f;
            Score += baseScore * Multiplier;

            Debug.Log($"Style Score Added: {baseScore} | Reason: {reason}");
        }

        public void ResetChain()
        {
            Chain = 0;
            Multiplier = 1f;
        }
    }
}
