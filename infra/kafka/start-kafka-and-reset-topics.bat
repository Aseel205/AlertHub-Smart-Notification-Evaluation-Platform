@echo off
echo =====================================
echo Starting Kafka Infrastructure
echo =====================================

REM ===== CONFIG =====
set KAFKA_HOME=C:\kafka\kafka_2.13-3.6.1
set KAFKA_BIN=%KAFKA_HOME%\bin\windows
set CONFIG_DIR=%KAFKA_HOME%\config
set BOOTSTRAP_SERVER=localhost:9092

REM ===== START ZOOKEEPER =====
echo.
echo Starting Zookeeper...
start "Zookeeper" cmd /k "%KAFKA_BIN%\zookeeper-server-start.bat %CONFIG_DIR%\zookeeper.properties"

REM Give Zookeeper time to start
timeout /t 10 /nobreak > nul

REM ===== START KAFKA BROKER =====
echo.
echo Starting Kafka Broker...
start "Kafka Broker" cmd /k "%KAFKA_BIN%\kafka-server-start.bat %CONFIG_DIR%\server.properties"

REM Give Kafka time to start
timeout /t 15 /nobreak > nul

REM ===== RESET TOPICS =====
echo.
echo Resetting Kafka Topics...

cd /d %KAFKA_BIN%

kafka-topics.bat --bootstrap-server %BOOTSTRAP_SERVER% --delete --topic jobs-queue
kafka-topics.bat --bootstrap-server %BOOTSTRAP_SERVER% --delete --topic notifications-queue

REM Topic deletion is async
timeout /t 5 /nobreak > nul

kafka-topics.bat --bootstrap-server %BOOTSTRAP_SERVER% --create --topic jobs-queue --partitions 1 --replication-factor 1
kafka-topics.bat --bootstrap-server %BOOTSTRAP_SERVER% --create --topic notifications-queue --partitions 1 --replication-factor 1

echo.
echo =====================================
echo Kafka is UP and topics are READY
echo =====================================
pause
