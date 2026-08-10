using UnityEngine;
using WebSwing.Core;

namespace WebSwing.City
{
    public class CityGenerator : MonoBehaviour
    {
        public int gridSize = 9;
        public float spacing = 26f;
        public float buildingSize = 12f;
        public float minHeight = 18f;
        public float maxHeight = 85f;

        public Material buildingMaterial;
        public Material groundMaterial;

        public void Generate()
        {
            transform.name = "GeneratedCity";

            CreateLightIfNeeded();
            CreateGround();
            CreateBuildings();
        }

        public Vector3 GetSpawnPoint()
        {
            return new Vector3(
                gridSize * spacing * 0.5f,
                maxHeight + 20f,
                gridSize * spacing * 0.5f
            );
        }

        private void CreateLightIfNeeded()
        {
            if (FindObjectOfType<Light>() == null)
            {
                GameObject lightObject = new GameObject("Sun");
                Light light = lightObject.AddComponent<Light>();

                light.type = LightType.Directional;
                light.intensity = 1.2f;
                light.color = new Color(1f, 0.95f, 0.9f);

                lightObject.transform.rotation = Quaternion.Euler(50f, -30f, 0f);
            }
        }

        private void CreateGround()
        {
            GameObject ground = GameObject.CreatePrimitive(PrimitiveType.Cube);
            ground.name = "Ground";
            ground.transform.SetParent(transform);

            float citySize = gridSize * spacing;

            ground.transform.position = new Vector3(citySize * 0.5f, -1f, citySize * 0.5f);
            ground.transform.localScale = new Vector3(citySize + 200f, 2f, citySize + 200f);

            if (groundMaterial != null)
            {
                Renderer renderer = ground.GetComponent<Renderer>();
                if (renderer != null)
                    renderer.material = groundMaterial;
            }
        }

        private void CreateBuildings()
        {
            for (int x = 0; x < gridSize; x++)
            {
                for (int z = 0; z < gridSize; z++)
                {
                    if (IsSpawnCell(x, z))
                        continue;

                    CreateBuilding(x, z);
                }
            }
        }

        private bool IsSpawnCell(int x, int z)
        {
            return x == gridSize / 2 && z == gridSize / 2;
        }

        private void CreateBuilding(int x, int z)
        {
            GameObject building = GameObject.CreatePrimitive(PrimitiveType.Cube);
            building.name = $"Building_{x}_{z}";
            building.transform.SetParent(transform);

            float height = Random.Range(minHeight, maxHeight);
            float width = buildingSize * Random.Range(0.75f, 1.2f);
            float depth = buildingSize * Random.Range(0.75f, 1.2f);

            building.transform.localScale = new Vector3(width, height, depth);

            building.transform.position = new Vector3(
                x * spacing + Random.Range(-2f, 2f),
                height * 0.5f,
                z * spacing + Random.Range(-2f, 2f)
            );

            if (buildingMaterial != null)
            {
                Renderer renderer = building.GetComponent<Renderer>();
                if (renderer != null)
                    renderer.material = buildingMaterial;
            }

            if (building.GetComponent<AnchorPoint>() == null)
            {
                building.AddComponent<AnchorPoint>();
            }
        }
    }
}
