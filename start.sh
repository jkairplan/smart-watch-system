#!/bin/bash
PROJECT_DIR="/Users/mac/Documents/内江师范数智瞭望系统-v2"

# 尝试多个可能的 Java 17 路径
if [ -d "$HOME/tools/amazon-corretto-17.jdk/Contents/Home" ]; then
  export JAVA_HOME=$HOME/tools/amazon-corretto-17.jdk/Contents/Home
elif [ -d "/usr/local/opt/openjdk@17" ]; then
  export JAVA_HOME=/usr/local/opt/openjdk@17
elif command -v /usr/libexec/java_home &>/dev/null; then
  export JAVA_HOME=$(/usr/libexec/java_home -v 17 2>/dev/null)
fi

# 尝试多个可能的 Maven 路径
MVN_CMD=""
if [ -f "$HOME/tools/maven/bin/mvn" ]; then
  MVN_CMD="$HOME/tools/maven/bin/mvn"
elif command -v mvn &>/dev/null; then
  MVN_CMD="mvn"
fi

export PATH=$JAVA_HOME/bin:$PATH:/usr/local/mysql/bin

echo "=== 启动后端 (端口 9000) ==="
cd "$PROJECT_DIR/backend-spring"
if [ -n "$MVN_CMD" ]; then
  $MVN_CMD spring-boot:run &
  BACKEND_PID=$!
  echo "后端 PID: $BACKEND_PID"
else
  echo "❌ 未找到 Maven，请安装 Maven 或检查路径"
  exit 1
fi

# 等待后端启动
sleep 15

echo "=== 启动管理前端 (端口 3000) ==="
cd "$PROJECT_DIR/admin-frontend"
npm run dev &
ADMIN_PID=$!
echo "管理前端 PID: $ADMIN_PID"

echo "=== 启动用户前端 (端口 3001) ==="
cd "$PROJECT_DIR/user-frontend"
npm run dev &
USER_PID=$!
echo "用户前端 PID: $USER_PID"

echo ""
echo "✅ 所有服务已启动！"
echo "   管理端: http://localhost:3000"
echo "   用户端: http://localhost:3001"
echo "   后端API: http://localhost:9000"
echo "   Socket.IO: ws://localhost:9090"
echo ""
echo "按 Ctrl+C 停止所有服务"

wait
