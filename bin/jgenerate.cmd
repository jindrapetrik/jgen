@echo off

set myInstallDir=c:\jgenerator

if "%IVGEN_HOME%"=="" goto haveInstallDir
set myInstallDir=%IVGEN_HOME%
:haveInstallDir

set myclasspath=%myInstallDir%\lib\jgen.jar;%myInstallDir%\lib\xalan.jar;%myInstallDir%\lib\xerces.jar;%classpath%

java -Dcom.iv.flash.installDir=%myInstallDir% -classpath %myclasspath% com.iv.flash.Generator %*