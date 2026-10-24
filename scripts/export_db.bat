@echo off
echo ==========================================================
echo Ceylon Explorer - Database Export Utility
echo ==========================================================

set ADB=C:\Users\User\AppData\Local\Android\Sdk\platform-tools\adb.exe
if not exist "%ADB%" (
    set ADB=adb
)

echo Extracting ceylon_explorer.db from connected device/emulator...
if not exist "database" mkdir database

"%ADB%" exec-out run-as com.ceylonexplorer.tourism cat databases/ceylon_explorer.db > database\ceylon_explorer_extracted.db

if exist "database\ceylon_explorer_extracted.db" (
    echo [SUCCESS] Database exported to database\ceylon_explorer_extracted.db
    echo You can open this file with DB Browser for SQLite or SQLiteStudio.
) else (
    echo [ERROR] Failed to extract database. Ensure app has run once on device/emulator.
)
