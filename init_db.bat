@echo off
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"
mysql.exe -u root -ppk20051108 --default-character-set=utf8mb4 < "D:\lvyou\sql\init.sql"
pause