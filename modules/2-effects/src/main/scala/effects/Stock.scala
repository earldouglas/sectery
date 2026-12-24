package sectery.effects

object Stock:
  case class Quote(
      symbol: String, // e.g. VOO
      currentPrice: Float, // e.g. 680.38
      changeOfTheDay: Option[Float], // e.g. 4.99
      changePercentageOfTheDay: Option[Float], // e.g. 0.7388
      changePercentageQoQ: Option[Float], // e.g. -6.0103
      changePercentageHoH: Option[Float], // e.g. -2.6406
      changePercentageYoY: Option[Float] // e.g. 6.3853
  ):
    def summary: String =
      List(
        Some(f"""${symbol}: ${currentPrice}%.2f"""),
        changeOfTheDay.map(x => f"""${x}%+.2f"""),
        changePercentageOfTheDay.map(x => f"""(${x}%+.2f%%)"""),
        changePercentageQoQ.map(x => f"""QoQ: ${x}%+.2f%%"""),
        changePercentageHoH.map(x => f"""HoH: ${x}%+.2f%%"""),
        changePercentageYoY.map(x => f"""YoY: ${x}%+.2f%%""")
      ).flatten
        .mkString(" ")

trait Stock[F[_]]:
  def getQuote(symbol: String): F[Option[Stock.Quote]]
