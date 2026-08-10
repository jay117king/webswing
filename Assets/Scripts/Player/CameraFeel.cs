using UnityEngine;

namespace WebSwing.Player
{
    public class CameraFeel : MonoBehaviour
    {
        public Rigidbody playerBody;
        public Camera cam;

        [Header("FOV")]
        public float baseFov = 68f;
        public float maxFov = 84f;
        public float speedForMaxFov = 35f;

        [Header("Motion Feel")]
        public float pitchInfluence = 0.35f;
        public float maxPitch = 18f;

        public float rollInfluence = 0.08f;
        public float maxRoll = 8f;

        public bool reduceMotionSickness = true;

        private float currentFov;

        private void Start()
        {
            if (cam == null)
                cam = GetComponent<Camera>();

            currentFov = baseFov;
        }

        private void LateUpdate()
        {
            if (cam == null || playerBody == null)
                return;

            float speed = playerBody.velocity.magnitude;

            float targetFov = Mathf.Lerp(
                baseFov,
                maxFov,
                Mathf.Clamp01(speed / speedForMaxFov)
            );

            currentFov = Mathf.Lerp(currentFov, targetFov, Time.deltaTime * 6f);
            cam.fieldOfView = currentFov;

            float pitch = 0f;
            float roll = 0f;

            if (reduceMotionSickness)
            {
                pitch = Mathf.Clamp(
                    -playerBody.velocity.y * pitchInfluence * 0.4f,
                    -maxPitch * 0.5f,
                    maxPitch * 0.5f
                );

                roll = Mathf.Clamp(
                    -Vector3.Dot(playerBody.velocity, transform.right) * rollInfluence * 0.3f,
                    -maxRoll * 0.3f,
                    maxRoll * 0.3f
                );
            }
            else
            {
                pitch = Mathf.Clamp(
                    -playerBody.velocity.y * pitchInfluence,
                    -maxPitch,
                    maxPitch
                );

                roll = Mathf.Clamp(
                    -Vector3.Dot(playerBody.velocity, transform.right) * rollInfluence,
                    -maxRoll,
                    maxRoll
                );
            }

            transform.localRotation = Quaternion.Euler(pitch, 0f, roll);
        }
    }
}
