using UnityEngine;
using UnityEngine.UI;
using WebSwing.Core;
using WebSwing.Player;
using WebSwing.City;
using WebSwing.UI;

namespace WebSwing.Bootstrap
{
    public class GameBootstrap : MonoBehaviour
    {
        public bool autoCreateCity = true;
        public bool createHUD = true;

        private void Awake()
        {
            CityGenerator city = null;

            if (autoCreateCity)
            {
                city = CreateCity();
            }

            Vector3 spawn = city != null
                ? city.GetSpawnPoint()
                : new Vector3(0f, 80f, 0f);

            CreatePlayer(spawn);

            if (createHUD)
            {
                CreateHUD();
            }
        }

        private CityGenerator CreateCity()
        {
            GameObject cityObject = new GameObject("CityGenerator");
            CityGenerator generator = cityObject.AddComponent<CityGenerator>();
            generator.Generate();
            return generator;
        }

        private void CreatePlayer(Vector3 spawn)
        {
            GameObject player = new GameObject("Player");
            player.transform.position = spawn;

            Rigidbody rb = player.AddComponent<Rigidbody>();
            rb.mass = 80f;
            rb.drag = 0.05f;
            rb.angularDrag = 5f;
            rb.useGravity = true;
            rb.interpolation = RigidbodyInterpolation.Interpolate;
            rb.collisionDetectionMode = CollisionDetectionMode.ContinuousDynamic;
            rb.constraints = RigidbodyConstraints.FreezeRotation;

            CapsuleCollider collider = player.AddComponent<CapsuleCollider>();
            collider.center = new Vector3(0f, -1f, 0f);
            collider.height = 2f;
            collider.radius = 0.4f;

            Camera cam = Camera.main;
            GameObject cameraObject;

            if (cam == null)
            {
                cameraObject = new GameObject("Main Camera");
                cameraObject.tag = "MainCamera";
                cam = cameraObject.AddComponent<Camera>();
                cameraObject.AddComponent<AudioListener>();
            }
            else
            {
                cameraObject = cam.gameObject;
                cameraObject.transform.SetParent(null);
            }

            cameraObject.transform.SetParent(player.transform);
            cameraObject.transform.localPosition = Vector3.zero;
            cameraObject.transform.localRotation = Quaternion.identity;

            cam.nearClipPlane = 0.05f;
            cam.farClipPlane = 2500f;
            cam.fieldOfView = 68f;
            cam.clearFlags = CameraClearFlags.SolidColor;
            cam.backgroundColor = new Color(0.03f, 0.04f, 0.08f, 1f);

            GameObject armRigObject = new GameObject("ArmRig");
            armRigObject.transform.SetParent(cameraObject.transform);
            armRigObject.transform.localPosition = Vector3.zero;

            ArmRig armRig = armRigObject.AddComponent<ArmRig>();

            Transform leftHand = CreateHand(
                armRigObject.transform,
                "LeftHand",
                new Vector3(-0.28f, -0.28f, 0.45f)
            );

            Transform rightHand = CreateHand(
                armRigObject.transform,
                "RightHand",
                new Vector3(0.28f, -0.28f, 0.45f)
            );

            WebGrapple leftWeb = CreateWebGrapple(
                player,
                leftHand,
                HandSide.Left,
                new Color(0.2f, 0.9f, 1f, 1f)
            );

            WebGrapple rightWeb = CreateWebGrapple(
                player,
                rightHand,
                HandSide.Right,
                new Color(1f, 1f, 1f, 1f)
            );

            armRig.leftHand = leftHand;
            armRig.rightHand = rightHand;
            armRig.leftWeb = leftWeb;
            armRig.rightWeb = rightWeb;

            SwingPlayer swingPlayer = player.AddComponent<SwingPlayer>();
            swingPlayer.cam = cam;
            swingPlayer.leftWeb = leftWeb;
            swingPlayer.rightWeb = rightWeb;

            CameraFeel cameraFeel = cameraObject.AddComponent<CameraFeel>();
            cameraFeel.playerBody = rb;
            cameraFeel.cam = cam;

            player.AddComponent<StyleScorer>();
            player.AddComponent<HapticsHelper>();
        }

        private Transform CreateHand(Transform parent, string name, Vector3 localPosition)
        {
            GameObject hand = GameObject.CreatePrimitive(PrimitiveType.Cube);

            Destroy(hand.GetComponent<Collider>());

            hand.name = name;
            hand.transform.SetParent(parent);
            hand.transform.localPosition = localPosition;
            hand.transform.localRotation = Quaternion.identity;
            hand.transform.localScale = new Vector3(0.08f, 0.05f, 0.24f);

            Renderer renderer = hand.GetComponent<Renderer>();

            if (renderer != null && renderer.material != null)
            {
                renderer.material.color = new Color(0.92f, 0.92f, 0.98f, 1f);
            }

            return hand.transform;
        }

        private WebGrapple CreateWebGrapple(GameObject player, Transform hand, HandSide side, Color color)
        {
            GameObject lineObject = new GameObject($"{side}WebLine");
            lineObject.transform.SetParent(player.transform);

            LineRenderer line = lineObject.AddComponent<LineRenderer>();
            line.positionCount = 2;
            line.startWidth = 0.035f;
            line.endWidth = 0.018f;
            line.useWorldSpace = true;
            line.enabled = false;
            line.startColor = color;
            line.endColor = color;

            Shader shader = Shader.Find("Universal Render Pipeline/Unlit");

            if (shader == null)
                shader = Shader.Find("Sprites/Default");

            if (shader == null)
                shader = Shader.Find("Standard");

            if (shader == null)
                shader = Shader.Find("Unlit/Color");

            if (shader != null)
            {
                Material material = new Material(shader);

                if (material.HasProperty("_Color"))
                {
                    material.color = color;
                }

                line.material = material;
            }

            WebGrapple web = player.AddComponent<WebGrapple>();
            web.side = side;
            web.hand = hand;
            web.line = line;
            web.webColor = color;

            return web;
        }

        private void CreateHUD()
        {
            GameObject canvasObject = new GameObject("HUDCanvas");

            Canvas canvas = canvasObject.AddComponent<Canvas>();
            canvas.renderMode = RenderMode.ScreenSpaceOverlay;

            CanvasScaler scaler = canvasObject.AddComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(1920f, 1080f);
            scaler.matchWidthOrHeight = 0.5f;

            canvasObject.AddComponent<GraphicRaycaster>();

            Text scoreText = CreateText(
                canvasObject.transform,
                "ScoreText",
                new Vector2(0f, 1f),
                new Vector2(0f, 1f),
                new Vector2(0f, 1f),
                new Vector2(30f, -30f),
                TextAnchor.UpperLeft,
                36,
                "SCORE 0"
            );

            Text speedText = CreateText(
                canvasObject.transform,
                "SpeedText",
                new Vector2(0f, 0f),
                new Vector2(0f, 0f),
                new Vector2(0f, 0f),
                new Vector2(30f, 30f),
                TextAnchor.LowerLeft,
                30,
                "SPEED 0"
            );

            Text chainText = CreateText(
                canvasObject.transform,
                "ChainText",
                new Vector2(0.5f, 1f),
                new Vector2(0.5f, 1f),
                new Vector2(0.5f, 1f),
                new Vector2(0f, -30f),
                TextAnchor.UpperCenter,
                32,
                "CHAIN 0"
            );

            HUDController hud = canvasObject.AddComponent<HUDController>();
            hud.scoreText = scoreText;
            hud.speedText = speedText;
            hud.chainText = chainText;
            hud.player = FindObjectOfType<Rigidbody>();
        }

        private Text CreateText(
            Transform parent,
            string name,
            Vector2 anchorMin,
            Vector2 anchorMax,
            Vector2 pivot,
            Vector2 anchoredPosition,
            TextAnchor alignment,
            int fontSize,
            string initialText)
        {
            GameObject textObject = new GameObject(name);

            RectTransform rectTransform = textObject.AddComponent<RectTransform>();
            rectTransform.SetParent(parent, false);
            rectTransform.anchorMin = anchorMin;
            rectTransform.anchorMax = anchorMax;
            rectTransform.pivot = pivot;
            rectTransform.anchoredPosition = anchoredPosition;
            rectTransform.sizeDelta = new Vector2(900f, 100f);

            Text text = textObject.AddComponent<Text>();
            text.text = initialText;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.fontSize = fontSize;
            text.alignment = alignment;
            text.color = Color.white;
            text.raycastTarget = false;

            return text;
        }
    }
}
