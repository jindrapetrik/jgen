@echo off

set myInstallDir=c:\Program Files\JGenerator

if "%IVGEN_HOME%"=="" goto haveInstallDir
set myInstallDir=%IVGEN_HOME%
:haveInstallDir

set libdir=%myInstallDir%\lib
set log4j=-Dlog4j.configuration=file:///%myInstallDir%\log4j.properties

set myclasspath=%libdir%\jgen.jar;%libdir%\xalan.jar;%libdir%\xerces.jar;%libdir%\xml-apis.jar;%libdir%\fop-0.20.1.jar;%libdir%\commons-jxpath-0.1-dev.jar;%libdir%\batik.jar;%libdir%\junit.jar;%libdir%\resin.jar;%libdir%\log4j.jar;%libdir%\ftp.jar;%classpath%

java -Xmx128M %log4j% -Dcom.iv.flash.installDir=%myInstallDir% -classpath %myclasspath% com.iv.flash.Generator %*