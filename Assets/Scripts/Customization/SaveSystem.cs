using System.IO;
using UnityEngine;

namespace WebSwing.Customization
{
    public static class SaveSystem
    {
        private static string ArmSavePath =>
            Path.Combine(Application.persistentDataPath, "arm_loadout.json");

        public static void SaveArmLoadout(ArmLoadout loadout)
        {
            string json = JsonUtility.ToJson(loadout, true);
            File.WriteAllText(ArmSavePath, json);
        }

        public static ArmLoadout LoadArmLoadout()
        {
            if (!File.Exists(ArmSavePath))
            {
                return new ArmLoadout();
            }

            string json = File.ReadAllText(ArmSavePath);
            return JsonUtility.FromJson<ArmLoadout>(json);
        }
    }
}
