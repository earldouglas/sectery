package sectery.usecases.responders

import munit.FunSuite
import sectery.domain.entities._
import sectery.effects._
import sectery.effects.id.Id
import sectery.effects.id.given

class StockResponderSuite extends FunSuite:

  test("@stock <symbol> produces quote") {

    given getQuote: Stock[Id] with
      override def getQuote(symbol: String): Id[Option[Stock.Quote]] =
        symbol match {
          case "VOO" =>
            Some:
              Stock.Quote(
                symbol = "VOO",
                currentPrice = 680.38f,
                changeOfTheDay = Some(4.99f),
                changePercentageOfTheDay = Some(0.7388f),
                changePercentageQoQ = Some(-6.0103f),
                changePercentageHoH = Some(-2.6406f),
                changePercentageYoY = Some(6.3853f)
              )
          case _ => throw new Exception("unexpected")
        }

    given getConfig: GetConfig[Id] with
      override def getConfig(
          nick: String,
          key: String
      ): Id[Option[String]] =
        None

    val obtained: List[Tx] =
      new StockResponder[Id]
        .respondToMessage(
          Rx("irc", "#foo", None, "bar", "@stock VOO")
        )

    val expected: List[Tx] =
      List(
        Tx(
          "irc",
          "#foo",
          None,
          "VOO: 680.38 +4.99 (+0.74%) QoQ: -6.01% HoH: -2.64% YoY: +6.39%"
        )
      )

    assertEquals(
      obtained = obtained,
      expected = expected
    )
  }

  test("@stock produces help with no user-configured symbol") {

    given getQuote: Stock[Id] with
      override def getQuote(symbol: String): Id[Option[Stock.Quote]] =
        ???

    given getConfig: GetConfig[Id] with
      override def getConfig(
          nick: String,
          key: String
      ): Id[Option[String]] =
        None

    val obtained: List[Tx] =
      new StockResponder[Id]
        .respondToMessage(
          Rx("irc", "#foo", None, "bar", "@stock")
        )

    val expected: List[Tx] =
      List(
        Tx(
          "irc",
          "#foo",
          None,
          "bar: Set default symbols with `@set stock <symbol1> [symbol2] ... [symbolN]`"
        )
      )

    assertEquals(
      obtained = obtained,
      expected = expected
    )
  }

  test("@stock produces quote with user-configured symbol") {

    given getQuote: Stock[Id] with
      override def getQuote(symbol: String): Id[Option[Stock.Quote]] =
        symbol match {
          case "VOO" =>
            Some:
              Stock.Quote(
                symbol = "VOO",
                currentPrice = 680.38f,
                changeOfTheDay = Some(4.99f),
                changePercentageOfTheDay = Some(0.7388f),
                changePercentageQoQ = Some(-6.0103f),
                changePercentageHoH = Some(-2.6406f),
                changePercentageYoY = Some(6.3853f)
              )
          case _ => throw new Exception("unexpected")
        }

    given getConfig: GetConfig[Id] with
      override def getConfig(
          nick: String,
          key: String
      ): Id[Option[String]] =
        (nick, key) match {
          case ("bar", "stock") =>
            Some("VOO")
          case _ => throw new Exception("unexpected")
        }

    val obtained: List[Tx] =
      new StockResponder[Id]
        .respondToMessage(
          Rx("irc", "#foo", None, "bar", "@stock")
        )

    val expected: List[Tx] =
      List(
        Tx(
          "irc",
          "#foo",
          None,
          "VOO: 680.38 +4.99 (+0.74%) QoQ: -6.01% HoH: -2.64% YoY: +6.39%"
        )
      )

    assertEquals(
      obtained = obtained,
      expected = expected
    )
  }

  test("@stock FOO produces unknown symbol error") {

    given getQuote: Stock[Id] with
      override def getQuote(symbol: String): Id[Option[Stock.Quote]] =
        None

    given getConfig: GetConfig[Id] with
      override def getConfig(
          nick: String,
          key: String
      ): Id[Option[String]] =
        None

    val obtained: List[Tx] =
      new StockResponder[Id]
        .respondToMessage(
          Rx("irc", "#foo", None, "bar", "@stock FOO")
        )

    val expected: List[Tx] =
      List(
        Tx("irc", "#foo", None, "FOO: stonk not found")
      )

    assertEquals(
      obtained = obtained,
      expected = expected
    )
  }
