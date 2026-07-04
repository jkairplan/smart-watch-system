# 在 VS Code 终端中运行此脚本，或加入 .zshrc
export JAVA_HOME=$HOME/tools/amazon-corretto-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$HOME/tools/maven/bin:$PATH:/usr/local/mysql/bin
echo "环境就绪: Java 17 + Maven 3.9.8 + MySQL"
