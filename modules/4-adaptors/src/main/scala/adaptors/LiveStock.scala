package sectery.adaptors

import java.net.URI
import sectery._
import sectery.control.Monad
import sectery.control.Monad._
import sectery.effects.HttpClient.Response
import sectery.effects._
import zio.json._

object FinnhubApi:

  import zio.json.DeriveJsonDecoder
  import zio.json.JsonDecoder

  case class Quote(
      c: Float, // current
      d: Option[Float], // change
      dp: Option[Float], // percent chnage
      h: Float, // high
      l: Float, // low
      o: Float, // open
      pc: Float, // previous close
      t: Long // time
  )

  object Quote:
    implicit val decoder: JsonDecoder[Quote] =
      DeriveJsonDecoder.gen[Quote]

  case class Metric(
      metric: Metrics
  )

  object Metric:
    implicit val decoder: JsonDecoder[Metric] =
      DeriveJsonDecoder.gen[Metric]

  case class Metrics(
      `13WeekPriceReturnDaily`: Option[Float],
      `26WeekPriceReturnDaily`: Option[Float],
      `52WeekPriceReturnDaily`: Option[Float]
  )

  object Metrics:
    implicit val decoder: JsonDecoder[Metrics] =
      DeriveJsonDecoder.gen[Metrics]

object LiveStock:
  def apply[F[_]: HttpClient: Monad](
      finnhubApiToken: String
  ): Stock[F] =
    new Stock:

      case class Quote(
          open: Float,
          high: Float,
          low: Float,
          current: Float,
          previousClose: Float
      )

      override def getQuote(symbol: String): F[Option[Stock.Quote]] =
        summon[HttpClient[F]]
          .request(
            method = "GET",
            url = new URI(
              s"""https://finnhub.io/api/v1/quote?symbol=${symbol}&token=${finnhubApiToken}"""
            ).toURL(),
            headers = Map.empty,
            body = None
          )
          .flatMap:
            case Response(200, _, body) =>
              body
                .fromJson[FinnhubApi.Quote] match
                case Right(q) if q.t != 0 =>
                  summon[HttpClient[F]]
                    .request(
                      method = "GET",
                      url = new URI(
                        s"""https://finnhub.io/api/v1/stock/metric?symbol=${symbol}&metric=all&token=${finnhubApiToken}"""
                      ).toURL(),
                      headers = Map.empty,
                      body = None
                    )
                    .map:
                      case Response(200, _, body) =>
                        body
                          .fromJson[FinnhubApi.Metric] match
                          case Right(m) =>
                            Some:
                              Stock.Quote(
                                symbol = symbol,
                                currentPrice = q.c,
                                changeOfTheDay = q.d,
                                changePercentageOfTheDay = q.dp,
                                changePercentageQoQ =
                                  m.metric.`13WeekPriceReturnDaily`,
                                changePercentageHoH =
                                  m.metric.`26WeekPriceReturnDaily`,
                                changePercentageYoY =
                                  m.metric.`52WeekPriceReturnDaily`
                              )
                          case _ => None
                      case _ => None
                case _ => summon[Monad[F]].pure(None)
            case _ => summon[Monad[F]].pure(None)
