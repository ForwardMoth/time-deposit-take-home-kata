# Time Deposit REST Client

Standalone Java 17 client module for consuming the Time Deposit API. It depends on the `api` contract module for shared request and response DTOs, the same types used by the server controllers.

## Build and install locally

From the `java` project directory:

```bash
mvn -pl client -am install
```

The artifact coordinates are:

```xml
<dependency>
    <groupId>org.ikigaidigital</groupId>
    <artifactId>time-deposit-client</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Usage

```java
import org.ikigaidigital.dto.TimeDepositPageRequest;
import org.ikigaidigital.dto.TimeDepositView;
import org.ikigaidigital.timedeposit.client.TimeDepositRestClient;

var client = new TimeDepositRestClient("https://deposits.example.com");
var firstPage = client.getTimeDeposits(new TimeDepositPageRequest(0, 20));
TimeDepositView firstDeposit = firstPage.content().get(0);
client.updateBalances();
```

Applications can also pass a configured Spring `RestClient` to add authentication, tracing, custom timeouts, or other HTTP interceptors. Non-2xx responses are surfaced as Spring `RestClientResponseException` instances.
