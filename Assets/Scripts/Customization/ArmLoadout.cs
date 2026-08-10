using System;
using UnityEngine;
using WebSwing.Player;

namespace WebSwing.Customization
{
    [Serializable]
    public class ArmLoadout
    {
        public string armName = "Skyborn";

        public float handScale = 1f;

        public Color armColor = Color.white;
        public Color glowColor = Color.cyan;

        public Color webColorLeft = Color.cyan;
        public Color webColorRight = Color.white;

        public void Apply(Transform leftHand, Transform rightHand, WebGrapple leftWeb, WebGrapple rightWeb)
        {
            if (leftHand != null)
            {
                leftHand.localScale = Vector3.one * handScale;

                Renderer renderer = leftHand.GetComponent<Renderer>();

                if (renderer != null && renderer.material != null)
                {
                    renderer.material.color = armColor;
                }
            }

            if (rightHand != null)
            {
                rightHand.localScale = Vector3.one * handScale;

                Renderer renderer = rightHand.GetComponent<Renderer>();

                if (renderer != null && renderer.material != null)
                {
                    renderer.material.color = armColor;
                }
            }

            if (leftWeb != null)
            {
                leftWeb.webColor = webColorLeft;

                if (leftWeb.line != null)
                {
                    leftWeb.line.startColor = webColorLeft;
                    leftWeb.line.endColor = webColorLeft;
                }
            }

            if (rightWeb != null)
            {
                rightWeb.webColor = webColorRight;

                if (rightWeb.line != null)
                {
                    rightWeb.line.startColor = webColorRight;
                    rightWeb.line.endColor = webColorRight;
                }
            }
        }
    }
}
