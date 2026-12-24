package sectery.adaptors

import java.net.URL
import munit.FunSuite
import sectery._
import sectery.effects.HttpClient.Response
import sectery.effects._
import sectery.effects.id._
import sectery.effects.id.given

class LiveStockSuite extends FunSuite:

  given httpClient: HttpClient[Id] =
    new HttpClient:
      override def request(
          method: String,
          url: URL,
          headers: Map[String, String],
          body: Option[String]
      ): Id[Response] =
        url.toString() match
          case "https://finnhub.io/api/v1/quote?symbol=VOO&token=alligator3" =>
            Response(
              status = 200,
              headers = Map.empty,
              body = Resource.read(
                "/io/finnhub/api/v1/quote?symbol=VOO&token=alligator3"
              )
            )
          case "https://finnhub.io/api/v1/quote?symbol=FOO&token=alligator3" =>
            Response(
              status = 200,
              headers = Map.empty,
              body = Resource.read(
                "/io/finnhub/api/v1/quote?symbol=FOO&token=alligator3"
              )
            )
          case "https://finnhub.io/api/v1/stock/metric?symbol=VOO&metric=all&token=alligator3" =>
            Response(
              status = 200,
              headers = Map.empty,
              body = Resource.read(
                "/io/finnhub/api/v1/stock/metric?symbol=VOO&metric=all&token=alligator3"
              )
            )

  test("Retrieve quote for VOO") {
    val expected: Stock.Quote =
      Stock.Quote(
        symbol = "VOO",
        currentPrice = 680.38f,
        changeOfTheDay = Some(4.99f),
        changePercentageOfTheDay = Some(0.7388f),
        changePercentageQoQ = Some(-6.0103f),
        changePercentageHoH = Some(-2.6406f),
        changePercentageYoY = Some(6.3853f)
      )
    assertEquals(
      obtained = LiveStock("alligator3").getQuote("VOO"),
      expected = Some(expected)
    )
  }

  test("Fail to find quote for FOO") {
    assertEquals(
      obtained = LiveStock("alligator3").getQuote("FOO"),
      expected = None
    )
  }
