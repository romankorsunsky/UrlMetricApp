# URL Shortening API 

The API should be providing website owners a limited set of utilities for streamlining\
the collection of data about the usage in their site. Generation of QR Codes for sales/events.

The API's main functions are:
    - Shorten a long URL into a short one.
    - Redirect a request used with a shortened URL to the original, long URL, (collecting data in parallel)
    - Create QR images of links when vendors want to increase exposure to events / sales


## Future Architectural Changes 
![Fix](https://img.shields.io/badge/Fix-orange?style=flat-square&logo=ifixit&logoColor=white)


- Add API rate limiter (probably with Redis)
- Finish the end points, including setting mTLS
- Finish writing tests, only the URL Service currently uses Testcontainers to test code, \
    so I need to cover more code with tests, and also test the Authentication Service for \
    user resgistration and publishing events to the message broker (RabbitMQ).

- Add statistic collection to links once visited.
