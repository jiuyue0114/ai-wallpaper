# 视频素材（不入库）

APK 运行时从 `assets/` 读 `w01.mp4` ~ `w04.mp4`，对应 App 里四段动画：

| 文件 | 动画 |
|---|---|
| `w01.mp4` | Claude · 月下持剑少女 |
| `w02.mp4` | ChatGPT · 星空塔罗龙娘 |
| `w03.mp4` | Gemini · 双剑少女 |
| `w04.mp4` | DeepSeek · 深海弓手 |

## 为什么不随仓库分发

原素材来自 [wynneceles/ai-boot-animations](https://github.com/wynneceles/ai-boot-animations)，授权为 **CC BY-NC-ND 4.0**（署名·非商业性使用·禁止演绎），不适合在仓库里二次分发重编码版本。请自行从原仓库获取 `loop.mp4`。

## 自己准备（推荐参数）

```bash
# 竖屏 720x1280、静音、H.264 baseline、循环友好
ffmpeg -i loop.mp4 -vf "scale=720:1280:force_original_aspect_ratio=increase,crop=720:1280" \
  -an -c:v libx264 -profile:v baseline -level 3.1 -pix_fmt yuv420p \
  -crf 26 -movflags +faststart w01.mp4
```

四段都放到 `assets/`，然后 `bash build.sh`。

> 任何 720×1280 的 mp4 都能直接用，不限定这四段；想换自己的视频，把文件名对到 `w01`~`w04` 即可（同时把 `MainActivity.java` 里的 `NAMES` 改掉）。
