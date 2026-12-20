# AI 动态壁纸

一个极简的安卓「视频动态壁纸」App：四段 AI 应用开机动画的循环片段，选一段就能设成桌面动态壁纸。

- 体积 2.7 MB，**完全离线**，不联网、无广告、无统计
- 只申请 `SET_WALLPAPER`（设置壁纸）和动态壁纸服务绑定所需的系统权限
- 视频静音播放，锁屏或切后台自动暂停，不空转耗电
- 不用 Gradle / Android Studio，`aapt2 + javac + d8 + apksigner` 就能出包

## 四段动画

| # | 名称 | 来源 |
|---|---|---|
| 1 | Claude · 月下持剑少女 | [ai-boot-animations](https://github.com/wynneceles/ai-boot-animations) |
| 2 | ChatGPT · 星空塔罗龙娘 | 同上 |
| 3 | Gemini · 双剑少女 | 同上 |
| 4 | DeepSeek · 深海弓手 | 同上 |

## 使用

1. 安装 APK，打开 App；
2. 点一段动画，再点「设为桌面壁纸」；
3. 系统跳到动态壁纸预览页，点「设置壁纸」生效；
4. 跳不过去也能手动走：桌面长按 → 壁纸 → 动态壁纸 → 「AI 动态壁纸」。

## 编译

需要 JDK 11+、Android SDK 里的 `aapt2 / d8 / zipalign / apksigner`，以及 `android.jar`。

```bash
# 修改 build.sh 顶部的 SDK 与 keystore 路径
bash build.sh
# 产物：AI动态壁纸.apk
```

工程结构：

```
AndroidManifest.xml
java/com/doubao/aiwall/MainActivity.java   # 选择界面
java/com/doubao/aiwall/Wallpaper.java      # 壁纸服务
res/xml/wallpaper.xml                      # 壁纸元数据
res/drawable/ic.xml, thumb.xml             # 图标与缩略图的占位图（纯 XML）
assets/w01.mp4 ... w04.mp4                 # 视频素材，不入库，见 assets/README.md
build.sh
```

### 关于图标

仓库里的 `ic.xml` / `thumb.xml` 是渐变占位图，保证克隆下来就能编译。
发布版 APK 用的是第 1 段动画（Claude · 月下持剑少女）的橙发持剑少女截图：
`ic.png` 为方形特写图标，`thumb.jpg` 为 9:16 竖版预览图。因为截图版权不在 MIT 范围内，
所以不随仓库分发。想要一模一样的外观：

```bash
# 任取一帧自己的视频，导出图标与缩略图
ffmpeg -i w01.mp4 -vf "crop=ih:ih,scale=192:192" -frames:v 1 res/drawable/ic.png
ffmpeg -i w01.mp4 -vf "scale=540:960:force_original_aspect_ratio=increase,crop=540:960" \
  -q:v 3 -frames:v 1 res/drawable/thumb.jpg
rm res/drawable/ic.xml res/drawable/thumb.xml   # 同名资源会冲突
bash build.sh
```

## 素材授权（重要）

**代码**：MIT，随便用。

**动画素材**：来自 wynneceles/ai-boot-animations，采用 [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/deed.zh-hans)：

- ✅ 个人自用、原样分享（注明出处）
- ❌ 商用（售卖、付费分发、商业宣传）
- ❌ 修改后再发布（补帧、调色、重剪、换音轨都算）

因此 **本仓库不包含 mp4**，请按 `assets/README.md` 自行放置。

## 版本

- `1.0.3`（versionCode 15）：图标与缩略图还原为持剑少女原图
- `1.0.2`（versionCode 14）：修复底部白边；图标临时换成插画，已废
- `1.0.1`（versionCode 13）：修白边，但图标/缩略图被改成纯 XML 渐变，已废

## 已知限制

- 华为/荣耀部分机型桌面不向壁纸下发翻页位置，壁纸不会随桌面滑动平移；本 App 已放弃该特性，画面固定居中。
- 鸿蒙/EMUI 多数机型不支持第三方单独设置锁屏壁纸，本 App 不提供该功能（避免连带改掉桌面）。
- 卸载 App 后动态壁纸会消失（壁纸服务随包删除），属系统机制。
