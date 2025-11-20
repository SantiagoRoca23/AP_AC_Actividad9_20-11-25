@echo off
echo Limpiando cache de Gradle...
echo.

REM Limpiar cache de metadata corrupta
if exist "%USERPROFILE%\.gradle\caches\modules-2\metadata-2.107\descriptors\com.android.databinding" (
    echo Eliminando metadata corrupta de data binding...
    rmdir /s /q "%USERPROFILE%\.gradle\caches\modules-2\metadata-2.107\descriptors\com.android.databinding"
)

REM Limpiar cache de metadata completa si es necesario
if exist "%USERPROFILE%\.gradle\caches\modules-2\metadata-2.107" (
    echo Limpiando cache de metadata...
    rmdir /s /q "%USERPROFILE%\.gradle\caches\modules-2\metadata-2.107"
)

REM Limpiar build del proyecto
if exist "build" (
    echo Limpiando directorio build del proyecto...
    rmdir /s /q "build"
)

if exist "app\build" (
    echo Limpiando directorio build de app...
    rmdir /s /q "app\build"
)

echo.
echo Cache limpiado exitosamente!
echo Ahora sincroniza el proyecto en Android Studio (File - Sync Project with Gradle Files)
pause



