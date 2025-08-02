dev-up:
	docker-compose up -d

dev-down:
	docker-compose down

clean-volumes:
	docker-compose down -v

build:
	mvn clean install -DskipTests=true

test:
	mvn test

inject-secrets:
	kubectl apply -f .secrets/dev/secrets.yaml

check:
	mvn checkstyle:check
