{ lib, stdenv, appimageTools, fetchurl, glib-networking, makeWrapper, release }:
let
  pname = "vyro";
  version = release.version;
  asset = release.linux.${stdenv.hostPlatform.system};
  src = fetchurl { inherit (asset) url hash; };
  contents = appimageTools.extract { inherit pname version src; };
in
appimageTools.wrapType2 {
  inherit pname version src;
  nativeBuildInputs = [ makeWrapper ];
  # alsa-plugins would hide the host's /etc/alsa and its PipeWire configuration in the FHS sandbox.
  extraPkgs = pkgs: with pkgs; [
    gtk3 webkitgtk_4_1 libsecret dbus glib-networking pipewire
  ];
  profile = ''
    export GIO_EXTRA_MODULES="${glib-networking}/lib/gio/modules''${GIO_EXTRA_MODULES:+:$GIO_EXTRA_MODULES}"
  '';
  extraInstallCommands = ''
    wrapProgram "$out/bin/vyro" --set VYRO_LAUNCHER "$out/bin/vyro"
    install -Dm644 ${contents}/Vyro.desktop $out/share/applications/Vyro.desktop
    sed -i "s|^Exec=.*|Exec=$out/bin/vyro %u|" $out/share/applications/Vyro.desktop
    install -Dm644 ${contents}/Vyro.png $out/share/icons/hicolor/512x512/apps/Vyro.png
  '';
  meta = {
    description = "YouTube Music desktop client";
    homepage = "https://github.com/MetrolistGroup/Metrolist";
    license = lib.licenses.gpl3;
    platforms = [ "x86_64-linux" "aarch64-linux" ];
    mainProgram = pname;
  };
}
