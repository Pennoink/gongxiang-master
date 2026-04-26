@echo off
echo.
echo [信息] 安装Web项目，生成node_modules文件夹。
echo.

%~d0
cd %~dp0

cd ..
npm install --registry=https://registry.npmmirror.com

pause