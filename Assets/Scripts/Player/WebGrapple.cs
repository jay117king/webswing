using UnityEngine;
using WebSwing.Core;

namespace WebSwing.Player
{
    public enum HandSide
    {
        Left,
        Right
    }

    public class WebGrapple : MonoBehaviour
    {
        public HandSide side;
        public Transform hand;
        public LineRenderer line;

        [Header("Web Settings")]
        public float maxDistance = 70f;
        public float aimAssistDegrees = 30f;
        public float springStrength = 45f;
        public float damper = 10f;
        public float maxOvershoot = 1.2f;
        public float minWebLength = 2f;
        public Color webColor = Color.white;

        [HideInInspector] public bool IsAttached;
        [HideInInspector] public Vector3 AnchorPosition;

        private Rigidbody rb;
        private float webLength;
        private Camera cam;

        public void Init(Rigidbody body, Camera mainCamera)
        {
            rb = body;
            cam = mainCamera;

            if (line != null)
            {
                line.enabled = false;
                line.positionCount = 2;
                line.startWidth = 0.035f;
                line.endWidth = 0.015f;
                line.startColor = webColor;
                line.endColor = webColor;
            }
        }

        public bool TryFire()
        {
            if (IsAttached || rb == null || cam == null)
                return false;

            Vector3 point;

            if (FindAnchor(out point))
            {
                Attach(point);
                return true;
            }

            return false;
        }

        public void Release()
        {
            if (!IsAttached)
                return;

            float speed = rb.velocity.magnitude;

            if (speed > 10f && rb.velocity.y > 0f && StyleScorer.Instance != null)
            {
                StyleScorer.Instance.AddScore(25f, "Perfect Release");
            }
            else if (speed > 5f && StyleScorer.Instance != null)
            {
                StyleScorer.Instance.AddScore(5f, "Release");
            }

            Detach();
        }

        private void Attach(Vector3 point)
        {
            AnchorPosition = point;
            webLength = Mathf.Max(minWebLength, Vector3.Distance(rb.position, point));
            IsAttached = true;

            if (line != null)
                line.enabled = true;

            if (HapticsHelper.Instance != null)
                HapticsHelper.Instance.Pulse(0.4f, 30f);
        }

        private void Detach()
        {
            IsAttached = false;

            if (line != null)
                line.enabled = false;
        }

        private void FixedUpdate()
        {
            if (!IsAttached || rb == null)
                return;

            Vector3 toAnchor = AnchorPosition - rb.position;
            float distance = toAnchor.magnitude;

            if (distance <= 0.001f)
                return;

            Vector3 direction = toAnchor / distance;

            if (distance > webLength)
            {
                float overshoot = distance - webLength;

                Vector3 springForce = direction * overshoot * springStrength;
                Vector3 radialVelocity = Vector3.Dot(rb.velocity, direction) * direction;
                Vector3 dampForce = -radialVelocity * damper;

                rb.AddForce(springForce + dampForce, ForceMode.Acceleration);

                if (overshoot > maxOvershoot)
                {
                    rb.position = AnchorPosition - direction * webLength;
                }
            }

            if (line != null)
            {
                line.SetPosition(0, hand != null ? hand.position : rb.position);
                line.SetPosition(1, AnchorPosition);
            }
        }

        private bool FindAnchor(out Vector3 point)
        {
            point = Vector3.zero;

            if (cam == null)
                cam = Camera.main;

            if (cam == null)
                return false;

            int ignoreRaycastLayer = LayerMask.GetMask("Ignore Raycast");
            int mask = ignoreRaycastLayer == 0 ? ~0 : ~ignoreRaycastLayer;

            Ray aimRay = new Ray(cam.transform.position, cam.transform.forward);
            RaycastHit hit;

            if (Physics.Raycast(aimRay, out hit, maxDistance, mask, QueryTriggerInteraction.Ignore))
            {
                var anchor = hit.collider.GetComponentInParent<AnchorPoint>();

                if (anchor != null && (rb == null || hit.collider.attachedRigidbody != rb))
                {
                    point = hit.point;
                    return true;
                }
            }

            Vector3 searchCenter = cam.transform.position + cam.transform.forward * maxDistance * 0.45f;
            Collider[] colliders = Physics.OverlapSphere(searchCenter, maxDistance * 0.55f, mask, QueryTriggerInteraction.Ignore);

            float bestScore = float.MaxValue;
            Vector3 bestPoint = Vector3.zero;

            foreach (Collider col in colliders)
            {
                if (col == null)
                    continue;

                if (rb != null && col.attachedRigidbody == rb)
                    continue;

                var anchor = col.GetComponentInParent<AnchorPoint>();

                if (anchor == null)
                    continue;

                Vector3 candidatePoint = col.ClosestPoint(cam.transform.position + cam.transform.forward * maxDistance);
                Vector3 directionToCandidate = candidatePoint - cam.transform.position;

                if (directionToCandidate.sqrMagnitude < 0.5f)
                    continue;

                float angle = Vector3.Angle(cam.transform.forward, directionToCandidate);

                if (angle > aimAssistDegrees)
                    continue;

                float score = angle * 2f + directionToCandidate.magnitude * 0.05f;

                if (score < bestScore)
                {
                    bestScore = score;
                    bestPoint = candidatePoint;
                }
            }

            if (bestScore < float.MaxValue)
            {
                point = bestPoint;
                return true;
            }

            return false;
        }
    }
}
