@echo off
chcp 65001 >nul
title PetMall Admin (5174)
cd /d %~dp0pet-mall-admin
if not exist node_modules (
  echo [INFO] Installing dependencies...
  call npm install --registry=https://registry.npmmirror.com
)
npm run dev
pause
