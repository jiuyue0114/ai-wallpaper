#!/usr/bin/env bash
# 不依赖 Gradle 的极简构建脚本：aapt2 -> javac -> d8 -> zipalign -> apksigner
set -e

# ===== 改这一块 =====
ANDROID_JAR="${ANDROID_JAR:-$HOME/android-tools/android-35/android.jar}"   # android.jar 路径
BT="${BT:-$HOME/android-tools/android-14}"                                # aapt2/d8/zipalign/apksigner 所在目录
KS="${KS:-./debug.keystore}"                                             # 签名文件
KS_ALIAS="${KS_ALIAS:-androiddebugkey}"                                    # 别名
KS_PASS="${KS_PASS:-android}"                                             # 密码
# ==================

AAPT2="$BT/aapt2"
D8="$BT/d8"
ZIPALIGN="$BT/zipalign"
APKSIGNER="$BT/apksigner"
OUT="AI动态壁纸.apk"

rm -rf build && mkdir -p build/gen build/classes build/dex

echo "[1] 资源编译 + 链接"
"$AAPT2" compile --dir res -o build/res.zip
"$AAPT2" link -o build/base.apk -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  -A assets \
  --java build/gen \
  build/res.zip

echo "[2] 编译 Java"
javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" \
  -d build/classes $(find java build/gen -name '*.java')

echo "[3] dex"
"$D8" --release --lib "$ANDROID_JAR" --min-api 21 \
  --output build/dex $(find build/classes -name '*.class')

cd build
echo "[4] 打包"
cp base.apk unaligned.apk
cp dex/classes.dex .
zip -q unaligned.apk classes.dex
cd ..

"$ZIPALIGN" -f 4 build/unaligned.apk build/aligned.apk

echo "[5] 签名"
"$APKSIGNER" sign --ks "$KS" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out "$OUT" build/aligned.apk

echo "[6] 校验"
"$APKSIGNER" verify --print-certs "$OUT"
echo "OK -> $OUT"
