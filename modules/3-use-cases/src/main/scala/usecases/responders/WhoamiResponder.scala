package sectery.usecases.responders

import sectery.control.Monad
import sectery.control.Monad._
import sectery.domain.entities._
import sectery.domain.operations.Auth
import sectery.usecases.AuthResponder

object WhoamiResponder:

  trait Permission

class WhoamiResponder[F[_]: Monad]
    extends AuthResponder[WhoamiResponder.Permission, F]:

  override def name = "@whoami"

  override def usage = "@whoami"

  private val whoami = """^@whoami\s*$""".r

  override def response(rx: Rx)(using
      auth: Auth[WhoamiResponder.Permission, F]
  ) =
    rx.message match
      case whoami() =>
        for
          principal <- auth.getAuth
          response <-
            summon[Monad[F]]
              .pure:
                List:
                  Tx(
                    service = rx.service,
                    channel = rx.channel,
                    thread = rx.thread,
                    message = s"${rx.nick}: You are ${rx.nick}."
                  )
        yield response
      case _ =>
        summon[Monad[F]].pure(Nil)
