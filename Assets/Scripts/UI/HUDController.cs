using UnityEngine;
using UnityEngine.UI;
using WebSwing.Core;

namespace WebSwing.UI
{
    public class HUDController : MonoBehaviour
    {
        public Text scoreText;
        public Text speedText;
        public Text chainText;

        public Rigidbody player;

        private void Update()
        {
            if (StyleScorer.Instance != null)
            {
                if (scoreText != null)
                {
                    scoreText.text = $"SCORE {Mathf.RoundToInt(StyleScorer.Instance.Score)}";
                }

                if (chainText != null)
                {
                    chainText.text = $"CHAIN {StyleScorer.Instance.Chain} x{StyleScorer.Instance.Multiplier:F1}";
                }
            }

            if (player != null && speedText != null)
            {
                speedText.text = $"SPEED {player.velocity.magnitude:0.0} m/s";
            }
        }
    }
}
