using UnityEngine;

namespace WebSwing.Core
{
    public class HapticsHelper : MonoBehaviour
    {
        public static HapticsHelper Instance { get; private set; }

        private void Awake()
        {
            if (Instance != null && Instance != this)
            {
                Destroy(gameObject);
                return;
            }
            Instance = this;
        }

        public void Pulse(float amplitude, float durationMilliseconds)
        {
#if UNITY_ANDROID && !UNITY_EDITOR
            // Simple vibration for MVP.
            // Later replace with advanced Android HapticManager.
            Handheld.Vibrate();
#endif
        }
    }
}
