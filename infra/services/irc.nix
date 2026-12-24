{
  pkgs,
  mavenHost,
  mavenUsername,
  mavenPassword,
  mavenRepo,
}:

let

  coursier = pkgs.fetchurl {
    url = "https://github.com/coursier/coursier/releases/download/v2.1.27/coursier.jar";
    sha256 = "sha256-jR4NaEpVwJgot6/aSBE5Ry2HoY4FRLuHXi5ePjAPZLM=";
  };

  sectery-irc = pkgs.stdenv.mkDerivation rec {

    pname = "sectery-irc";
    version = "latest.integration";

    buildInputs = [
      pkgs.jre
    ];

    outputHashAlgo = "sha256";
    outputHashMode = "recursive";
    outputHash = "sha256-+1hetm5rmPeIvm40ODk7fYH+QHji6TclGeFTfXpmv1M=";

    src = null;
    dontUnpack = true;

    installPhase = ''

      mkdir -p $out/cache

      java -jar ${coursier} fetch \
        --ttl 0s \
        --credentials "${mavenHost} ${mavenUsername}:${mavenPassword}" \
        --repository "${mavenRepo}" \
        --cache $out/cache \
        com.earldouglas:sectery-irc_3:${version}

      find $out/cache \
        -name "sectery-irc_3-*.jar" \
          -exec cp {} $out/sectery-irc.jar \;

      rm -rf $out/cache
    '';
  };

in
{

  # Service account ####################################################
  users.groups.irc = { };
  users.users.irc = {
    group = "irc";
    isSystemUser = true;
  };

  # Service ############################################################
  systemd.services.irc = {
    enable = true;
    description = "irc";
    after = [ "network.target" ];
    wantedBy = [ "multi-user.target" ];
    serviceConfig = {
      ExecStart = "${pkgs.jdk25}/bin/java -server -Xms192m -Xmx192m -jar ${sectery-irc}/sectery-irc.jar";
      Restart = "always";
      User = "irc";
    };
    environment = {
      RABBIT_MQ_HOSTNAME = builtins.getEnv "RABBIT_MQ_HOSTNAME";
      RABBIT_MQ_PORT = builtins.getEnv "RABBIT_MQ_PORT";
      RABBIT_MQ_USERNAME = builtins.getEnv "RABBIT_MQ_USERNAME";
      RABBIT_MQ_PASSWORD = builtins.getEnv "RABBIT_MQ_PASSWORD";
      IRC_USER = builtins.getEnv "IRC_USER";
      IRC_PASS = builtins.getEnv "IRC_PASS";
      IRC_HOST = builtins.getEnv "IRC_HOST";
      IRC_PORT = builtins.getEnv "IRC_PORT";
      IRC_CHANNELS = builtins.getEnv "IRC_CHANNELS";
    };
  };
  services.cron = {
    enable = true;
    systemCronJobs = [
      "0 0 * * * systemctl restart irc" # https://xkcd.com/1495/
    ];
  };

}
