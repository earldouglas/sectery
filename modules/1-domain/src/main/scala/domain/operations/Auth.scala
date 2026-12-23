package sectery.domain.operations

trait Auth[P, F[_]]:
  def getAuth: F[P]
