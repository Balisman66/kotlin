# Pool Live Tour Max 1.4.1.0 — material descompilado

> En este repo el material va comprimido en `Game3D.zip`, adjunto a la
> release `game3d-1.4.1.0` de este repositorio (descarga junto a esta carpeta).
> SHA-256 del zip: `66da04a7b653e27311602df2b71bd83c1f6e285d8dba001dfb5bd92649d0fbcb`.
> Descarga directa: https://github.com/Balisman66/kotlin/releases/download/game3d-1.4.1.0/Game3D.zip
> Dentro del zip está esta misma carpeta completa, incluido el audio
> decodificado (22 WAV en `assets-extracted/audio/`): descomprimir para usarla.

Juego: **Pool Live Tour Max** (RETA Games), paquete `com.PoolLiveTour`, versionCode 42 / versionName 1.4.1.0.
Fuente: XAPK de APKPure (244,4 MiB, variante armeabi-v7a) verificado por SHA-256
`4facce73e6c1e99002221909e03b0c55f7784e900e0c262c380552ef6c453837` (publicado en la ficha de APKPure).
Unity 6000.3.9f1 · IL2CPP metadata v39 · minSdk 25 · targetSdk 36.

## Estructura

- `java/` — Java legible del APK: jadx (5.533 clases) + 356 clases recuperadas con dex2jar+CFR
  (paquetes `com.google.android.gms`, `com.android.billingclient`, `com.google.android.play`,
  `com.unity3d.player`), que jadx no había generado. Total 5.889 `.java`.
  Las 8.837 clases `.smali` de apktool tienen su equivalente Java (las de `auth-api-phone`/
  `auth-api` viven en `p001authapiphone/` y `p000authapi/`, renombre de jadx).
- `apktool/` — smali (8.837), recursos decodificados, `AndroidManifest.xml`, `apktool.yml`.
- `unity-il2cpp/` — Cpp2IL (pre-release.21, soporta metadata v39) sobre la variante arm64:
  `dll/` 186 ensamblados DummyDll y `diffable-cs/` 14.594 `.cs` (firmas, sin cuerpos).
- `assets-extracted/` — bundles Addressables + `data.unity3d` con UnityPy:
  4.220 texturas PNG, 4.079 sprites PNG, 133 mallas OBJ, 11 TextAsset,
  17.475 JSON typetree, 858 MonoBehaviour JSON + 5.224 en crudo, `containers.txt` (920 rutas).
  Los 22 AudioClip están decodificados a WAV en `audio/` (desde
  `sharedassets0.resource` FSB5/Vorbis del bundle original, vía FMOD).
- `links/` — URLs encontradas en Java/smali/nativo/metadata/assets (`links-clean.txt`, 259 únicas; `links-all.txt`).
- `scripts/` — scripts usados (descarga APKPure, extracción de bundles).

## Herramientas

apktool 2.9.3 · jadx 1.5.1 · Cpp2IL 2022.1.0-pre-release.21 · UnityPy · dex2jar 2.4 + CFR 0.152 ·
SteamCMD (descarga Steam anónima: bloqueada, el juego exige licencia en cuenta).

## Notas

- Los binarios originales (XAPK/APK, `.so`, bundles) no se versionan (ver `.gitignore`);
  quedan en `/tmp/opencode/PoolLiveTourMax-APKPure/` fuera del repo.
- El código C# del juego está en `libil2cpp.so` (nativo): hay firmas/estructura, no lógica completa.
- Sin credenciales de Unity Gaming Services el multijugador no es reproducible desde este material.
