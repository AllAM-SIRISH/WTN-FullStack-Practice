# Monolith vs Microservices
| Aspect | Monolith | Iris Campus Microservices |
|---|---|---|
| Deployment | One application | Student, Course, Marks deploy independently |
| Scaling | Scale whole application | Scale a service by demand |
| Data | Often one shared schema | Each service owns its database |
| Communication | In-process calls | REST/Feign and Kafka events |
| Failure isolation | A fault may affect whole app | Circuit breaker and service isolation |
| Complexity | Easier initially | Discovery, gateway, monitoring, deployment overhead |
