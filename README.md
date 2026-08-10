# WebSwing

**Design your arms. Claim the skyline. Become momentum.**

A premium first-person mobile swinging game built in Unity.

## Prototype Features

- True first-person camera
- Left + Right independent web swinging
- Physics-based momentum and tension
- Procedural placeholder city
- Style scoring + chain multiplier
- Basic HUD (Score / Speed / Chain)
- Arm rig with reactive hands
- Camera FOV + motion feel
- Haptics helper
- Arm loadout save/load starter
- Full GameBootstrap (creates everything at runtime)

## Quick Start (Unity)

1. Install **Unity 2022 LTS** or **Unity 6 LTS** with **Android Build Support**
2. Clone this repo
3. Open the project in Unity Hub
4. Open or create scene `Assets/Scenes/MainPrototype.unity`
5. Create an empty GameObject named `GameBootstrap`
6. Add the `GameBootstrap` component
7. Press **Play**

## Controls

### Editor
| Input | Action |
|-------|--------|
| Left Mouse / D | Right web |
| Right Mouse / A | Left web |
| Hold | Maintain tension |
| Release | Let go (Perfect Release scoring) |

### Android
| Input | Action |
|-------|--------|
| Tap/hold left half | Left web |
| Tap/hold right half | Right web |
| Release | Let go |

## Project Structure

```
Assets/
  Scripts/
    Bootstrap/     GameBootstrap.cs
    City/          CityGenerator.cs
    Core/          AnchorPoint, StyleScorer, HapticsHelper
    Customization/ ArmLoadout, SaveSystem
    Player/        SwingPlayer, WebGrapple, ArmRig, CameraFeel
    UI/            HUDController
  Scenes/
  Prefabs/
  Materials/
  Art/
  Audio/
```

## Android Build

1. File → Build Settings → Android → Switch Platform
2. Player Settings:
   - Package Name: `com.yourname.webswing`
   - Minimum API: 24
   - Scripting Backend: IL2CPP
   - Target Architectures: ARM64
3. Build APK or Build and Run

## Roadmap

- [ ] Better swing feel tuning
- [ ] Real arm models + animations
- [ ] Full Arm Workshop UI
- [ ] Handcrafted districts (Neon Core, Old Town, Iron Docks, Glasswater)
- [ ] Near-miss + trick system
- [ ] Dynamic audio + haptics
- [ ] Photo mode
- [ ] Performance pass for mid-range Android

---

*WebSwing is not about being a superhero. It is about becoming momentum.*
