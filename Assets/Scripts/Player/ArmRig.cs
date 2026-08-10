using UnityEngine;

namespace WebSwing.Player
{
    public class ArmRig : MonoBehaviour
    {
        public Transform leftHand;
        public Transform rightHand;

        public WebGrapple leftWeb;
        public WebGrapple rightWeb;

        public float returnSpeed = 8f;
        public float reachStrength = 0.25f;

        private Vector3 leftDefaultLocalPosition;
        private Vector3 rightDefaultLocalPosition;

        private Quaternion leftDefaultLocalRotation;
        private Quaternion rightDefaultLocalRotation;

        private void Start()
        {
            if (leftHand != null)
            {
                leftDefaultLocalPosition = leftHand.localPosition;
                leftDefaultLocalRotation = leftHand.localRotation;
            }

            if (rightHand != null)
            {
                rightDefaultLocalPosition = rightHand.localPosition;
                rightDefaultLocalRotation = rightHand.localRotation;
            }
        }

        private void LateUpdate()
        {
            UpdateHand(leftHand, leftWeb, leftDefaultLocalPosition, leftDefaultLocalRotation);
            UpdateHand(rightHand, rightWeb, rightDefaultLocalPosition, rightDefaultLocalRotation);
        }

        private void UpdateHand(
            Transform hand,
            WebGrapple web,
            Vector3 defaultPosition,
            Quaternion defaultRotation)
        {
            if (hand == null)
                return;

            if (web != null && web.IsAttached)
            {
                Vector3 toAnchor = web.AnchorPosition - hand.position;

                if (toAnchor.sqrMagnitude > 0.001f)
                {
                    Quaternion targetRotation = Quaternion.LookRotation(toAnchor);
                    hand.rotation = Quaternion.Slerp(hand.rotation, targetRotation, Time.deltaTime * 20f);
                }

                Vector3 reachPosition = defaultPosition + Vector3.forward * reachStrength;
                hand.localPosition = Vector3.Lerp(hand.localPosition, reachPosition, Time.deltaTime * returnSpeed);
            }
            else
            {
                hand.localPosition = Vector3.Lerp(hand.localPosition, defaultPosition, Time.deltaTime * returnSpeed);
                hand.localRotation = Quaternion.Slerp(hand.localRotation, defaultRotation, Time.deltaTime * returnSpeed);
            }
        }
    }
}
