GRADLE = gradlew.bat

eureka-dev:
	$(GRADLE) :service-registry:bootRun

gateway-dev:
	$(GRADLE) :api-gateway:bootRun

# identity-dev:
# 	$(GRADLE) :identity-service:bootRun

# thesis-dev:
# 	$(GRADLE) :thesis-service:bootRun

run-dev:
	$(MAKE) -j 4 eureka-dev gateway-dev
