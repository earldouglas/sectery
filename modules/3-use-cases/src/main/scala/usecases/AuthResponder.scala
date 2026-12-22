package sectery.usecases

import sectery.domain.entities.Rx
import sectery.domain.entities.Tx
import sectery.domain.operations.Auth

trait AuthResponder[P, F[_]]:
  def name: String
  def usage: String
  def response(rx: Rx)(using Auth[P, F]): F[List[Tx]]
