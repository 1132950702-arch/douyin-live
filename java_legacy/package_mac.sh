#!/bin/bash

# 设置应用名称和版本
APP_NAME="抖音点赞感谢"
APP_VERSION="1.0.0"
MAIN_JAR="target/douyin-like-notifier-1.0.0.jar"
ICON_PATH="src/main/resources/static/cat-icon.png" # 暂时使用现有图片作为图标，实际应为.icns

# 确保 Maven 构建成功
echo "正在构建项目..."
./mvnw clean package -DskipTests

if [ ! -f "$MAIN_JAR" ]; then
    echo "错误: JAR文件未找到! build失败?"
    exit 1
fi

echo "正在打包 macOS 应用..."

# 检查 jpackage 是否存在
if ! command -v jpackage &> /dev/null; then
    echo "错误: jpackage 未找到。请确保你安装了 JDK 14 或更高版本。"
    exit 1
fi

# 创建输出目录
OUTPUT_DIR="dist"
rm -rf "$OUTPUT_DIR"
mkdir -p "$OUTPUT_DIR"

# 运行 jpackage
# 注意：没有 .icns 图标时，jpackage 会使用默认图标
# --icon "$ICON_PATH" \

jpackage \
  --name "$APP_NAME" \
  --input target \
  --main-jar douyin-like-notifier-1.0.0.jar \
  --type app-image \
  --dest "$OUTPUT_DIR" \
  --java-options "-Dfile.encoding=UTF-8" \
  --app-version "$APP_VERSION" \
  --mac-package-name "com.likenotifier"

echo "打包完成！应用位于 $OUTPUT_DIR/$APP_NAME.app"
echo "你可以双击运行它。"
