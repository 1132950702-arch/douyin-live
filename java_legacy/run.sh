#!/bin/bash

# 抖音直播点赞感谢系统启动脚本

echo "========================================"
echo "启动抖音直播点赞感谢系统..."
echo "========================================"

# 检查Java版本
if ! command -v java &> /dev/null
then
    echo "错误: 未找到Java！"
    echo "请先安装Java 17或更高版本"
    echo "下载地址: https://adoptium.net/"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "错误: Java版本过低 (当前: $JAVA_VERSION, 需要: 17+)"
    echo "请升级到Java 17或更高版本"
    exit 1
fi

echo "Java版本检查通过 ✓"

# 检查Maven
if ! command -v mvn &> /dev/null
then
    echo "警告: 未找到Maven，尝试使用Maven Wrapper..."
    if [ ! -f "./mvnw" ]; then
        echo "错误: Maven Wrapper也不存在！"
        echo "请先安装Maven或生成Maven Wrapper"
        exit 1
    fi
    MVN_CMD="./mvnw"
else
    MVN_CMD="mvn"
    echo "Maven检查通过 ✓"
fi

# 编译打包
echo ""
echo "正在编译打包..."
$MVN_CMD clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "编译失败！请检查错误信息"
    exit 1
fi

echo "编译完成 ✓"
echo ""

# 运行应用
echo "========================================"
echo "启动应用..."
echo "========================================"
java -jar target/douyin-like-notifier-1.0.0.jar
