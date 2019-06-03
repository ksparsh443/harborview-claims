#!/bin/sh
# Manual release, run from a developer's machine. Sample values: the hosts and the account are invented.
# There is no pipeline, no approval step and no rollback: the old WAR files are overwritten.
set -e

mvn -q package -DskipTests

scp claims-web/target/claims-web-3.4.1.war tomcat@hv-web-01:/opt/tomcat7/webapps/claims.war
scp claims-services/target/claims-services-3.4.1.war tomcat@hv-app-01:/opt/tomcat7/webapps/claims-services.war

ssh tomcat@hv-web-01 "/opt/tomcat7/bin/shutdown.sh; sleep 5; /opt/tomcat7/bin/startup.sh"
ssh tomcat@hv-app-01 "/opt/tomcat7/bin/shutdown.sh; sleep 5; /opt/tomcat7/bin/startup.sh"

echo "Released. Check http://hv-web-01:8080/claims by hand."
