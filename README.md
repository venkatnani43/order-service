# Order Service — Spring Boot + OpenShift practice

A small Java 17 / Spring Boot REST API with in-memory dummy order data.

## Endpoints

- `GET /api/orders` — returns all three sample orders.
- `GET /api/orders/101` — returns one order.
- `GET /api/orders/999` — returns HTTP 404 with a JSON error.

## Run locally

Requirements: Java 17 and Maven 3.6+.

```bash
mvn clean package
java -jar target/order-service.jar
```

Try:

```bash
curl http://localhost:8080/api/orders
curl http://localhost:8080/api/orders/101
```

## Build and push the container image

Replace `<dockerhub-username>` with your Docker Hub username.

```bash
mvn clean package
docker build -t <dockerhub-username>/order-service:1.0 .
docker login
docker push <dockerhub-username>/order-service:1.0
```

Keep the Docker Hub repository public for the simplest first deployment, or configure an image pull secret for a private repository.

## Deploy to OpenShift

First, log in to your OpenShift cluster from the web console using **Copy login command** (top-right user menu), then run the displayed `oc login ...` command in a terminal where the `oc` CLI is installed.

```bash
oc new-project order-management

oc new-app --docker-image=docker.io/<dockerhub-username>/order-service:1.0 --name=order-service

oc expose service/order-service

oc get pods
oc get services
oc get routes
```

Open the hostname shown by `oc get routes` and append `/api/orders`.

## Scale to three pods

```bash
oc scale deployment/order-service --replicas=3
oc get pods -w
```

Check the desired and ready replicas:

```bash
oc get deployment order-service
```

## Update the application later

After changing code, rebuild and push a new image tag, for example `1.1`:

```bash
mvn clean package
docker build -t <dockerhub-username>/order-service:1.1 .
docker push <dockerhub-username>/order-service:1.1
oc set image deployment/order-service order-service=docker.io/<dockerhub-username>/order-service:1.1
oc rollout status deployment/order-service
```

Rollback if needed:

```bash
oc rollout undo deployment/order-service
```

## Notes

- This sample uses an in-memory list; orders reset whenever the pod restarts.
- The container listens on port `8080`.
- `oc new-app` creates the Deployment and Service. `oc expose service` creates the external Route.
- For a private image repository, create/configure an image pull secret before deployment.
