package sectery.usecases.responders

import munit.FunSuite
import sectery.domain.entities._
import sectery.domain.operations.Auth
import sectery.effects._
import sectery.effects.id.Id
import sectery.effects.id.given

class WhoamiResponderSuite extends FunSuite:

  test("@whoami produces who i am") {

    given auth: Auth[WhoamiResponder.Permission, Id] =
      new Auth:
        override val getAuth =
          new WhoamiResponder.Permission {}

    val obtained: List[Tx] =
      new WhoamiResponder[Id]
        .response(
          Rx("irc", "#foo", None, "bar", "@whoami")
        )

    val expected: List[Tx] =
      List(Tx("irc", "#foo", None, "bar: You are bar."))

    assertEquals(
      obtained = obtained,
      expected = expected
    )
  }
