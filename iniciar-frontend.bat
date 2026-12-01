@echo off
cd /d "%~dp0ecommerce-frontend"
if not exist node_modules (
  echo Instalando dependencias. Puede tardar unos minutos, no cierres esta ventana...
  call npm install
)
echo.
echo Iniciando el front. Cuando termine de compilar, abre http://localhost:4200 en el navegador.
call npm start
pause
