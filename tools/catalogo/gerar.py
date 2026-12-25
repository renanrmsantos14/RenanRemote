#!/usr/bin/env python3
"""Gera o catálogo de códigos IR do app a partir do Flipper-IRDB (CC0) e das tabelas em extras/. Ver README.md."""

import argparse
import base64
import collections
import json
import os
import re
import subprocess
import sys
import unicodedata

COMMIT = "677dcea60a8bcfb4071062bbb6bf518768505628"

HERE = os.path.dirname(os.path.abspath(__file__))
OUTPUT = os.path.join(HERE, "..", "..", "app", "src", "main", "assets", "catalogo")

TYPES = {
    "tv": ["TVs"],
    "som": ["SoundBars", "Audio_and_Video_Receivers", "Speakers"],
    "decodificador": ["Cable_Boxes", "Streaming_Devices"],
    "projetor": ["Projectors"],
    "ventilador": ["Fans"],
    "luz": ["LED_Lighting"],
    "ar": ["ACs"],
}
KEY_ENUM = os.path.join(
    HERE, "..", "..", "core", "src", "main", "kotlin", "br", "renan", "renanremote",
    "catalog", "Key.kt",
)
LOOSE_BRAND = "Outras"

# Tabelas de ar do SmartIR (MIT), copiadas sem mudança do commit do README. Cada uma traz um sinal por
# estado (modo, ventilação e grau); o controle básico do app não tem ventilação, então fica a automática.
SMARTIR = os.path.join(HERE, "extras", "smartir")
SMARTIR_FAN = "auto"
SMARTIR_BY_DEGREE = (("cool", "Cool"), ("heat", "Heat"))
SMARTIR_SINGLE = (("dry", "Dry"), ("fan_only", "Fan"), ("heat_cool", "Auto"))
SMARTIR_SINGLE_DEGREE = 23
BROADLINK_IR = 0x26

# Controle ZH/JT-03 (de fábrica Chigo), o do Komeco Maxime. A base só tem esse sinal gravado em parte
# (Chigo KRF-51G: frio até 24), então o perfil sai da regra do sinal, com os tempos e os bytes que o
# controle de verdade mandou nas gravações; só o grau muda.
ZHJT_PROFILE = ("Komeco", "Controle ZH/JT-03", "gerado/zh-jt-03")
ZHJT_HEADER = (6100, 7350)
ZHJT_MARK, ZHJT_ZERO, ZHJT_ONE = 570, 540, 1640
ZHJT_REMOTE = 0xD5
# O controle também manda qual botão foi apertado por último: liga/desliga, grau para cima e o que as
# gravações trazem no seco e no auto.
ZHJT_POWER_KEY, ZHJT_UP_KEY, ZHJT_MODE_KEY = 0x00, 0x02, 0x05
# Liga, ventilação e aletas: ligado no automático, ligado na baixa (o seco só tem essa) e desligado.
ZHJT_ON, ZHJT_ON_LOW, ZHJT_OFF = 0x1A, 0x7A, 0x38
# Modo nos 3 bits altos do byte, grau menos 16 nos 5 baixos (o 32 é 0x10: não cabe em meio byte).
ZHJT_AUTO, ZHJT_COOL, ZHJT_DRY, ZHJT_FAN, ZHJT_HEAT = 0x00, 0x20, 0x40, 0x60, 0x80
ZHJT_DEGREES = range(16, 33)

# Aparelho que outra marca vende com o mesmo controle: o perfil aparece também nela, para quem escolhe a
# marca que está escrita no aparelho. O Komeco Maxime é de fábrica Chigo, que tem dois sinais.
ALSO_SOLD_AS = {"ACs/Chigo/Chigo_CS-21H3A-B155AF.ir": ("Komeco",)}
# O assistente testa os códigos de uma marca na ordem do arquivo: estes passam à frente dos outros dela.
TESTED_FIRST = {ZHJT_PROFILE[2]}

# Os mesmos rótulos de IrProtocol (core/.../ir/IrCode.kt).
PROTOCOLS = {
    "NEC", "NECext", "NEC42", "NEC42ext", "Samsung32", "RC5", "RC5X", "RC6",
    "SIRC", "SIRC15", "SIRC20", "Kaseikyo", "RCA", "Pioneer",
}
DEFAULT_CARRIER = 38000
CARRIER_RANGE = range(30000, 60001)
MAX_DURATION = 2**31 - 1
# O Android recusa transmitir mais de 2 s de uma vez, contando a pausa que o app põe no fim da gravação
# (RAW_GAP do IrEncoder.kt). Quem passa disso é tecla segurada: as repetições vêm depois de uma pausa longa.
MAX_SIGNAL = 2_000_000
RAW_GAP = 40_000
HELD_GAP = 20_000
MIN_FRAME = 6


def normalize(name):
    """`VOL+` → `vol_up`, `Ch -` → `ch_down`, `Play/Pause` → `play_pause`."""
    text = unicodedata.normalize("NFKD", name)
    text = "".join(c for c in text if not unicodedata.combining(c)).lower().strip()
    # Sinal sozinho é a própria tecla (traço do canal digital, "+" genérico), não "aumentar".
    if text in ("+", "-"):
        return "plus" if text == "+" else "minus"
    text = text.replace("+", " up ")
    # Hífen entre letras só separa ("e-manual"); nas pontas ou antes de espaço é "diminuir".
    text = re.sub(r"(?<![a-z0-9])-|-(?![a-z0-9])", " down ", text)
    return "_".join(re.findall(r"[a-z0-9]+", text))


def compact(name):
    return normalize(name).replace("_", "")


def known_ids():
    """Os ids do enum Key: a tabela não pode emitir um que o app não conheça."""
    with open(KEY_ENUM, encoding="utf-8") as file:
        body = file.read().split("enum class Key {")[1]
    return set(re.findall(r"\b[A-Z][A-Z0-9_]*\b", re.sub(r"//.*", "", body)))


class Names:
    """Tabela de sinônimos (nomes.json): a parte do tipo vale mais que a comum."""

    def __init__(self, path):
        with open(path, encoding="utf-8") as file:
            data = json.load(file)
        unknown = {key_id for section in data.values() for key_id in section} - known_ids()
        if unknown:
            sys.exit(f"nomes.json: ids fora de Key.kt: {sorted(unknown)}")
        self.tables = {}
        for tipo in TYPES:
            exact, loose = {}, {}
            for section in ("comum", tipo):
                section_exact, section_loose = {}, {}
                for key_id, synonyms in data.get(section, {}).items():
                    for synonym in synonyms:
                        # Nome só de símbolos (">>|") não sobrevive à normalização.
                        if compact(synonym):
                            target, word = section_loose, compact(synonym)
                        else:
                            target, word = section_exact, synonym
                        if target.setdefault(word, key_id) != key_id:
                            sys.exit(f"nomes.json: '{synonym}' repetido em '{section}'")
                exact.update(section_exact)
                loose.update(section_loose)
            self.tables[tipo] = (exact, loose)

    def key_id(self, tipo, name):
        exact, loose = self.tables[tipo]
        word = compact(name)
        return loose.get(word, "") if word else exact.get(name.strip(), "")


def signals(path):
    """Cada sinal do .ir como um dicionário; começa em `name:` e termina em `#`."""
    current = None
    with open(path, encoding="utf-8-sig", errors="replace") as file:
        for line in file:
            line = line.strip()
            if line.startswith("#"):
                if current is not None:
                    yield current
                    current = None
                continue
            field, separator, value = line.partition(":")
            if not separator:
                continue
            if field == "name":
                if current is not None:
                    yield current
                current = {"name": value.strip()}
            elif current is not None:
                current[field] = value.strip()
    if current is not None:
        yield current


def little_endian(value):
    parts = (value or "").split()
    if len(parts) != 4 or not all(re.fullmatch(r"[0-9A-Fa-f]{2}", p) for p in parts):
        return None
    return int.from_bytes(bytes.fromhex("".join(parts)), "little")


def encode(signal):
    """Devolve (texto do IrCode, None) ou (None, motivo do descarte)."""
    kind = signal.get("type")
    if kind == "parsed":
        protocol = signal.get("protocol")
        if protocol not in PROTOCOLS:
            return None, "protocolo desconhecido"
        address = little_endian(signal.get("address"))
        command = little_endian(signal.get("command"))
        if address is None or command is None:
            return None, "endereço ou comando inválido"
        return f"P {protocol} {address:X} {command:X}", None
    if kind == "raw":
        frequency = signal.get("frequency", "")
        if not frequency:
            carrier = DEFAULT_CARRIER
        elif re.fullmatch(r"[0-9]+", frequency):
            carrier = int(frequency)
        else:
            return None, "frequência inválida"
        if carrier not in CARRIER_RANGE:
            return None, "frequência fora de 30–60 kHz"
        data = signal.get("data", "").split()
        if not data:
            return None, "data vazio"
        if not all(re.fullmatch(r"[0-9]+", d) and 0 < int(d) <= MAX_DURATION for d in data):
            return None, "data inválido"
        durations = fit([int(d) for d in data])
        if not durations:
            return None, "gravação longa demais para transmitir"
        return f"R {carrier} " + ",".join(map(str, durations)), None
    return None, "tipo de sinal desconhecido"


def fit(durations):
    """A gravação como cabe numa transmissão: de tecla segurada fica o 1º quadro; vazia se ele não serve."""
    if sum(durations) + (RAW_GAP if len(durations) % 2 else 0) <= MAX_SIGNAL:
        return durations
    end = next((i for i in range(1, len(durations), 2) if durations[i] >= HELD_GAP), 0)
    frame = durations[:end]
    return frame if len(frame) >= MIN_FRAME and sum(frame) + RAW_GAP <= MAX_SIGNAL else []


def broadlink(code):
    """Durações em µs de um pacote IR do Broadlink em Base64, sem a pausa do fim."""
    packet = base64.b64decode(code)
    if packet[:1] != bytes([BROADLINK_IR]):
        sys.exit("extras/smartir: pacote que não é de infravermelho")
    # O segundo byte manda repetir o sinal; a gravação do app sai uma vez só.
    if packet[1]:
        sys.exit("extras/smartir: pacote com repetição, que o gerador não converte")
    data = packet[4 : 4 + int.from_bytes(packet[2:4], "little")]
    durations, i = [], 0
    while i < len(data):
        ticks, i = data[i], i + 1
        # Zero avisa que a duração não coube num byte: vem nos dois seguintes.
        if ticks == 0:
            ticks, i = int.from_bytes(data[i : i + 2], "big"), i + 2
        # A unidade do Broadlink é 2^-15 s, na conta que a documentação do protocolo indica.
        durations.append(round(ticks * 8192 / 269))
    # Duração zero é pacote cortado ou com enchimento dentro do tamanho: o Android recusa transmitir.
    if not all(durations):
        sys.exit("extras/smartir: pacote com duração zero")
    # O pacote termina na pausa até o próximo envio, que não faz parte do sinal.
    return durations if len(durations) % 2 else durations[:-1]


def smartir_profiles():
    """Um perfil de ar por tabela: desligar, frio e calor grau a grau, e seco, ventilar e auto."""
    profiles = []
    for name in sorted(f for f in os.listdir(SMARTIR) if f.endswith(".json")):
        with open(os.path.join(SMARTIR, name), encoding="utf-8") as file:
            table = json.load(file)
        if (table["supportedController"], table["commandsEncoding"]) != ("Broadlink", "Base64"):
            sys.exit(f"extras/smartir/{name}: só tabela do Broadlink em Base64")
        commands = table["commands"]
        degrees = range(int(table["minTemperature"]), int(table["maxTemperature"]) + 1)
        states = [("Off", commands["off"])]
        states += [(f"{label}_{d}", commands[mode][SMARTIR_FAN][str(d)])
                   for mode, label in SMARTIR_BY_DEGREE for d in degrees]
        states += [(label, commands[mode][SMARTIR_FAN][str(SMARTIR_SINGLE_DEGREE)])
                   for mode, label in SMARTIR_SINGLE]
        keys = []
        for label, code in states:
            durations = fit(broadlink(code))
            if not durations:
                sys.exit(f"extras/smartir/{name}: '{label}' longo demais para transmitir")
            keys.append((label.upper(), label, f"R {DEFAULT_CARRIER} " + ",".join(map(str, durations))))
        models = [m for m in table["supportedModels"] if m.lower() != "unknown"]
        model = clean(", ".join(models)) or "SmartIR " + name[: -len(".json")]
        profiles.append((clean(table["manufacturer"]), model, f"smartir/codes/climate/{name}", keys))
    return profiles


def zhjt(button, power, mode, degree):
    """Um estado do ZH/JT-03: 6 bytes, cada um depois do seu inverso, do bit mais baixo ao mais alto."""
    durations = list(ZHJT_HEADER)
    # Os dois primeiros são o temporizador e a luz, o turbo e a trava: tudo desligado.
    for value in (0, 0, button, power, mode | degree - ZHJT_DEGREES[0], ZHJT_REMOTE):
        for byte in (value ^ 0xFF, value):
            for bit in range(8):
                durations += (ZHJT_MARK, ZHJT_ONE if byte >> bit & 1 else ZHJT_ZERO)
    return durations + [ZHJT_MARK, ZHJT_HEADER[1], ZHJT_MARK]


def zhjt_profile():
    """O perfil do ZH/JT-03: desligar, frio e calor grau a grau, e seco, ventilar e auto."""
    states = [("Off", ZHJT_POWER_KEY, ZHJT_OFF, ZHJT_COOL, 23)]
    states += [(f"{label}_{d}", ZHJT_UP_KEY, ZHJT_ON, mode, d)
               for label, mode in (("Cool", ZHJT_COOL), ("Heat", ZHJT_HEAT)) for d in ZHJT_DEGREES]
    # Seco e auto não têm grau: o controle manda sempre 25.
    states += [("Dry", ZHJT_MODE_KEY, ZHJT_ON_LOW, ZHJT_DRY, 25),
               ("Fan", ZHJT_UP_KEY, ZHJT_ON, ZHJT_FAN, 23),
               ("Auto", ZHJT_MODE_KEY, ZHJT_ON, ZHJT_AUTO, 25)]
    keys = [(label.upper(), label, f"R {DEFAULT_CARRIER} " + ",".join(map(str, zhjt(*state))))
            for label, *state in states]
    return (*ZHJT_PROFILE, keys)


def clean(text):
    """Sem tabulação nem quebra de linha: são os separadores do formato."""
    return " ".join("".join(c if c.isprintable() else " " for c in text).split())


def source_files(root):
    for folder, subfolders, files in os.walk(root):
        subfolders.sort()
        for name in sorted(files):
            if name.lower().endswith(".ir"):
                yield os.path.join(folder, name)


def read_type(source, tipo, names):
    """Perfis do tipo como (marca, modelo, origem, teclas), mais os contadores."""
    profiles = []
    stats = collections.Counter()
    discarded = collections.Counter()
    unnamed = collections.Counter()
    for category in TYPES[tipo]:
        root = os.path.join(source, category)
        if not os.path.isdir(root):
            sys.exit(f"pasta ausente na fonte: {category}")
        for path in source_files(root):
            stats["arquivos"] += 1
            parts = os.path.relpath(path, root).split(os.sep)
            brand = clean(parts[0].replace("_", " ")) if len(parts) > 1 else LOOSE_BRAND
            model = clean("/".join(parts[1:] or parts)[: -len(".ir")].replace("_", " "))
            keys, used = [], set()
            for signal in signals(path):
                code, reason = encode(signal)
                if reason:
                    discarded[reason] += 1
                    continue
                name = clean(signal["name"])
                key_id = names.key_id(tipo, name)
                if not key_id:
                    unnamed[normalize(name) or name] += 1
                elif key_id in used:
                    stats["id repetido"] += 1
                    key_id = ""
                else:
                    used.add(key_id)
                    stats["com id"] += 1
                keys.append((key_id, name, code))
            if not keys:
                discarded["perfil sem tecla válida"] += 1
                continue
            stats["teclas"] += len(keys)
            origin = os.path.relpath(path, source).replace(os.sep, "/")
            profiles.append((brand, model, origin, keys))
    return profiles, stats, discarded, unnamed


def merge_brands(profiles):
    """Junta grafias que só diferem em maiúsculas: fica a mais usada."""
    spellings = collections.defaultdict(collections.Counter)
    for brand, *_ in profiles:
        spellings[brand.casefold()][brand] += 1
    chosen = {k: min(c, key=lambda b: (-c[b], b)) for k, c in spellings.items()}
    merged = [(chosen[b.casefold()], m, o, k) for b, m, o, k in profiles]
    merged.sort(key=lambda p: (p[0].casefold(), p[2] not in TESTED_FIRST, p[1].casefold(), p[2]))
    return merged


def write(path, lines):
    with open(path, "w", encoding="utf-8", newline="\n") as file:
        file.write("".join(line + "\n" for line in lines))


def head_commit(source):
    result = subprocess.run(
        ["git", "-C", source, "rev-parse", "HEAD"], capture_output=True, text=True
    )
    return result.stdout.strip()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--fonte", required=True, help="pasta do Flipper-IRDB")
    parser.add_argument("--qualquer-commit", action="store_true")
    parser.add_argument("--sem-id", type=int, default=0, metavar="N",
                        help="lista os N nomes sem id mais comuns de cada tipo")
    args = parser.parse_args()

    head = head_commit(args.fonte)
    if head != COMMIT and not args.qualquer_commit:
        sys.exit(f"fonte no commit {head or '(sem git)'}; esperado {COMMIT} (--qualquer-commit pula)")
    commit = head or "desconhecido"

    names = Names(os.path.join(HERE, "nomes.json"))
    extras = {"ar": smartir_profiles() + [zhjt_profile()]}
    unknown = {key_id for *_, keys in extras["ar"] for key_id, *_ in keys} - known_ids()
    if unknown:
        sys.exit(f"perfis fora do Flipper-IRDB: ids fora de Key.kt: {sorted(unknown)}")
    os.makedirs(OUTPUT, exist_ok=True)
    index = [f"commit\t{commit}", "# tipo\tmarcas\tperfis\tteclas"]
    table = [("tipo", "arquivos", "perfis", "marcas", "teclas", "com id", "% com id", "bytes")]
    details = []
    total_bytes = 0

    for tipo in TYPES:
        profiles, stats, discarded, unnamed = read_type(args.fonte, tipo, names)
        added = extras.get(tipo, []) + [(brand, model, origin, keys) for _, model, origin, keys in profiles
                                        for brand in ALSO_SOLD_AS.get(origin, ())]
        added_keys = [key_id for *_, keys in added for key_id, *_ in keys]
        profiles = merge_brands(profiles + added)
        for field, count in (("arquivos", len(added)), ("teclas", len(added_keys)),
                             ("com id", sum(map(bool, added_keys)))):
            stats[field] += count
        brands = len({p[0] for p in profiles})
        lines = []
        for brand, model, origin, keys in profiles:
            lines.append(f"P\t{brand}\t{model}\t{origin}")
            lines.extend(f"K\t{key_id}\t{name}\t{code}" for key_id, name, code in keys)
        path = os.path.join(OUTPUT, f"{tipo}.txt")
        write(path, lines)
        size = os.path.getsize(path)
        total_bytes += size
        index.append(f"{tipo}\t{brands}\t{len(profiles)}\t{stats['teclas']}")
        known = stats["com id"]
        table.append((tipo, stats["arquivos"], len(profiles), brands, stats["teclas"],
                      known, f"{100 * known / max(stats['teclas'], 1):.1f}", size))
        details.append(f"{tipo}: sinônimos repetidos no mesmo perfil: {stats['id repetido']}; "
                       f"descartes: {dict(sorted(discarded.items())) or 'nenhum'}")
        if args.sem_id:
            top = sorted(unnamed.items(), key=lambda item: (-item[1], item[0]))[: args.sem_id]
            details.append("  sem id: " + " | ".join(f"{n} {c}" for n, c in top))

    write(os.path.join(OUTPUT, "indice.txt"), index)
    for row in table:
        print("".join(f"{str(cell):>15}" for cell in row))
    print(*details, sep="\n")
    print(f"total dos arquivos por tipo: {total_bytes} bytes")


if __name__ == "__main__":
    main()
