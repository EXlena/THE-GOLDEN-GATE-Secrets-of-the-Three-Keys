@echo off
cd /d "%~dp0"
if exist target\the-golden-gate-1.0.0.jar (java -jar target\the-golden-gate-1.0.0.jar) else (java -jar the-golden-gate.jar)
pause
