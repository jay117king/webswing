using UnityEngine;

namespace WebSwing.Player
{
    [RequireComponent(typeof(Rigidbody))]
    public class SwingPlayer : MonoBehaviour
    {
        public Camera cam;
        public WebGrapple leftWeb;
        public WebGrapple rightWeb;

        [Header("Feel")]
        public float alignToVelocitySpeed = 5f;
        public float maxFallSpeed = -80f;

        private Rigidbody rb;

        private int leftFingerId = -1;
        private int rightFingerId = -1;

        private void Awake()
        {
            rb = GetComponent<Rigidbody>();

            rb.interpolation = RigidbodyInterpolation.Interpolate;
            rb.collisionDetectionMode = CollisionDetectionMode.ContinuousDynamic;
            rb.constraints = RigidbodyConstraints.FreezeRotation;
            rb.centerOfMass = new Vector3(0f, -1f, 0f);

            int ignoreLayer = LayerMask.NameToLayer("Ignore Raycast");

            if (ignoreLayer != -1)
            {
                foreach (Collider col in GetComponentsInChildren<Collider>())
                {
                    col.gameObject.layer = ignoreLayer;
                }
            }
        }

        private void Start()
        {
            if (cam == null)
                cam = Camera.main;

            if (leftWeb != null)
                leftWeb.Init(rb, cam);

            if (rightWeb != null)
                rightWeb.Init(rb, cam);
        }

        private void Update()
        {
            HandleTouch();
            HandleEditor();
        }

        private void FixedUpdate()
        {
            AlignBodyToVelocity();
            ClampFallSpeed();
        }

        private void HandleTouch()
        {
            foreach (Touch touch in Input.touches)
            {
                bool leftSide = touch.position.x < Screen.width * 0.5f;

                if (touch.phase == TouchPhase.Began)
                {
                    if (leftSide && leftFingerId == -1)
                    {
                        leftFingerId = touch.fingerId;

                        if (leftWeb != null)
                            leftWeb.TryFire();
                    }
                    else if (!leftSide && rightFingerId == -1)
                    {
                        rightFingerId = touch.fingerId;

                        if (rightWeb != null)
                            rightWeb.TryFire();
                    }
                }
                else if (touch.phase == TouchPhase.Ended || touch.phase == TouchPhase.Canceled)
                {
                    if (touch.fingerId == leftFingerId)
                    {
                        leftFingerId = -1;

                        if (leftWeb != null)
                            leftWeb.Release();
                    }
                    else if (touch.fingerId == rightFingerId)
                    {
                        rightFingerId = -1;

                        if (rightWeb != null)
                            rightWeb.Release();
                    }
                }
            }
        }

        private void HandleEditor()
        {
#if UNITY_EDITOR || UNITY_STANDALONE
            if (Input.GetKeyDown(KeyCode.A) || Input.GetKeyDown(KeyCode.LeftArrow))
            {
                if (leftWeb != null)
                    leftWeb.TryFire();
            }

            if (Input.GetKeyUp(KeyCode.A) || Input.GetKeyUp(KeyCode.LeftArrow))
            {
                if (leftWeb != null)
                    leftWeb.Release();
            }

            if (Input.GetKeyDown(KeyCode.D) || Input.GetKeyDown(KeyCode.RightArrow))
            {
                if (rightWeb != null)
                    rightWeb.TryFire();
            }

            if (Input.GetKeyUp(KeyCode.D) || Input.GetKeyUp(KeyCode.RightArrow))
            {
                if (rightWeb != null)
                    rightWeb.Release();
            }

            if (Input.GetMouseButtonDown(0))
            {
                if (rightWeb != null)
                    rightWeb.TryFire();
            }

            if (Input.GetMouseButtonUp(0))
            {
                if (rightWeb != null)
                    rightWeb.Release();
            }

            if (Input.GetMouseButtonDown(1))
            {
                if (leftWeb != null)
                    leftWeb.TryFire();
            }

            if (Input.GetMouseButtonUp(1))
            {
                if (leftWeb != null)
                    leftWeb.Release();
            }
#endif
        }

        private void AlignBodyToVelocity()
        {
            if (rb.velocity.sqrMagnitude < 4f)
                return;

            Vector3 flatVelocity = rb.velocity;
            flatVelocity.y = 0f;

            if (flatVelocity.sqrMagnitude < 0.1f)
                return;

            Quaternion targetRotation = Quaternion.LookRotation(flatVelocity.normalized, Vector3.up);
            transform.rotation = Quaternion.Slerp(transform.rotation, targetRotation, Time.fixedDeltaTime * alignToVelocitySpeed);
        }

        private void ClampFallSpeed()
        {
            if (rb.velocity.y < maxFallSpeed)
            {
                Vector3 velocity = rb.velocity;
                velocity.y = maxFallSpeed;
                rb.velocity = velocity;
            }
        }
    }
}
