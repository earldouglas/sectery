package sectery.usecases

import sectery.control.Monad._
import sectery.control._
import sectery.domain.entities._
import sectery.domain.operations.Auth
import sectery.effects._
import sectery.usecases.responders._

class Responders[
    F[_] //
    : Btc //
    : Counter //
    : Eval //
    : Frinkiac //
    : Morbotron //
    : GetConfig //
    : GetWx //
    : Grab //
    : Hack //
    : HttpClient //
    : Krypto //
    : LastMessage //
    : Monad //
    : Now //
    : Points //
    : Quote //
    : SetConfig //
    : Stock //
    : Tell //
    : Traversable //
    : Geode //
]:

  val responders: List[Responder[F]] =
    val allExceptHelp: List[Responder[F]] =
      List(
        new AsciiResponder,
        new BlinkResponder,
        new BtcResponder,
        new CountResponder,
        new EvalResponder,
        new FrinkiacResponder,
        new MorbotronResponder,
        new GetResponder,
        new HackResponder,
        new HtmlResponder,
        new KryptoResponder,
        new MorseResponder,
        new PingResponder,
        new PointsResponder,
        new QuoteResponder,
        new SetResponder,
        new StockResponder,
        new SubstituteResponder,
        new TellResponder,
        new TimeResponder,
        new VersionResponder,
        new WxResponder,
        new GeodeResponder,
        new GrabResponder // keep this one last, since it writes the current message to LAST_MESSAGE_V2
      )
    new HelpResponder(allExceptHelp) :: allExceptHelp

  val whoamiResponder: AuthResponder[WhoamiResponder.Permission, F] =
    new WhoamiResponder

  def respondToMessage(rx: Rx): F[List[Tx]] =

    given whoamiAuth: Auth[WhoamiResponder.Permission, F] =
      new Auth[WhoamiResponder.Permission, F]:
        override val getAuth: F[WhoamiResponder.Permission] =
          summon[Monad[F]].pure:
            new WhoamiResponder.Permission {}

    summon[Monad[F]].reduce(
      whoamiResponder.response(rx),
      summon[Traversable[F]]
        .traverse(responders)(_.respondToMessage(rx))
        .map(_.flatten)
    )(_ ++ _)
