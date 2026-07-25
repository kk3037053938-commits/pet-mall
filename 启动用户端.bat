@echo off
chcp 65001 >nul
title PetMall Web (5173)
cd /d %~dp0pet-mall-web
if not exist node_modules (
  echo [INFO] Installing dependencies...
  call npm install --registry=https://registry.npmmirror.com
)
npm run dev
pause
