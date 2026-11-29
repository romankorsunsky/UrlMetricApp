# URL Shortening API 

The API should be providing website owners a limited set of utilities for streamlining\
the collection of data about the usage in their site. Generation of QR Codes for sales/events.

The API's main functions are:
    - Shorten a long URL into a short one.
    - Redirect a request used with a shortened URL to the original, long URL, (collecting data in parallel)
    - Create QR images of links when vendors want to increase exposure to events / sales
## Architecture overview

The API has a gateway written in Java with Spring Boot. The gateway is a thin layer that uses 
gRPC clients to talk to services, and returns regular JSON responses using HTTP/1.1 to users.

The authentication/authorization service is written in Go.
Some of the user lifecycle events are published to a message broker (RabbitMQ),
that let's other services learn of such user lifecycle events. (creation / deletion / updates etc.)

The service that does the heavy lifting of redirecting short URLs to the original long ones, uses Redis
for caching (for now).

## Future Architectural Changes 
![Fix](https://img.shields.io/badge/Fix-orange?style=flat-square&logo=ifixit&logoColor=white)


- Add API rate limiter (probably with Redis)
- Finish the end points, including setting mTLS
- Finish writing tests, only the URL Service currently uses Testcontainers to test code, \
    so I need to cover more code with tests, and also test the Authentication Service for \
    user resgistration and publishing events to the message broker (RabbitMQ).

- Add statistic collection to links once visited.

- The caching layer in the URL shortening service uses Redis, which is distributed. I am not sure where
it sits, but it introduces a network hop still. We alleviate pressure from the Database (Postgres), but
we don't decrease the latency as much as we could if we used a local cache for super hot URLs.
So we should think about addinga Caffeine local cache or something like that, and think how to solve the problem
of the cache consistency (with the Redis one which will serve as the truth source?).
