"""Check a fresh Forge GameTest world after shutdown. Requires Python 3.11+."""

import argparse
import gzip
import tomllib
from pathlib import Path


def check_world(world: Path, mode: str):
    # Forge persists registry IDs as NBT string tags named K in its world snapshot.
    with gzip.open(world / "level.dat") as stream:
        snapshot = stream.read()

    def check_registration(path, expected):
        name = ("maledict:" + path).encode()
        key = b"\x08\x00\x01K" + len(name).to_bytes(2, "big") + name
        if (key in snapshot) != expected:
            raise AssertionError(f"{path}: expected registered={expected} for {mode}")

    check_registration("lightfall_codex", True)
    for item in ("transcendence_rune", "transcendence_upgrade_orb"):
        check_registration(item, mode == "modern")
    check_registration("crown_mirage", mode != "absent")
    check_registration("ephemeral_banquet", mode != "absent")
    for entity in ("bound_proliferant", "bound_ossiferous"):
        check_registration(entity, mode == "modern")

    config = world / "serverconfig" / "irons_spellbooks-server.toml"
    if config.exists() != (mode != "absent"):
        raise AssertionError(f"Unexpected Iron server config state for {mode}")
    if (world / "serverconfig" / "maledict-banquet.toml").exists() != (mode == "modern"):
        raise AssertionError(f"Unexpected banquet config state for {mode}")
    if mode != "legacy":
        return

    # 3.4 silently uses evocation defaults when it cannot discover a spell's config.
    with config.open("rb") as stream:
        spells = tomllib.load(stream)["Spells"]
    expected = {
        "abandon_body": (3, 24),
        "disjunction": (7, 24),
        "somatic_discord": (7, 14),
        "material_dissolution": (7, 28),
        "eightfold_manifestation": (8, 36),
        "denial_of_creation": (3, 150),
    }
    actual = {key.removeprefix("maledict:"): value for key, value in spells.items()
              if key.startswith("maledict:")}
    if actual.keys() != expected.keys():
        raise AssertionError(f"Unexpected legacy spell list: {list(actual)}")
    for name, (level, cooldown) in expected.items():
        spell = actual[name]
        if not (spell["Enabled"] and spell["AllowCrafting"] and spell["School"] == "maledict:transcendence"
                and spell["MaxLevel"] == level and spell["CooldownInSeconds"] == cooldown):
            raise AssertionError(f"Unexpected config for {name}: {spell}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("mode", choices=("absent", "legacy", "modern"))
    parser.add_argument("world", type=Path, help="The directory printed after 'GameTest world'")
    args = parser.parse_args()
    check_world(args.world, args.mode)
    print(f"Iron compatibility checks passed ({args.mode})")
