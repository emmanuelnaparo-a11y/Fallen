@echo off
cd /d "%~dp0"
where node >nul 2>nul || (echo Instale o Node.js LTS em nodejs.org e abra este arquivo de novo. & pause & exit /b 1)
node publicar.mjs
pause
