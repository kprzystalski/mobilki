"""Pobiera oficjalne pliki Gradle Wrapper 8.11.1 przed otwarciem Android Studio."""
from pathlib import Path
from urllib.request import urlopen
import hashlib

ROOT = Path(__file__).resolve().parent
BASE = 'https://raw.githubusercontent.com/gradle/gradle/v8.11.1/'
JAR = 'gradle/wrapper/gradle-wrapper.jar'
EXPECTED = '2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046'

for name in (JAR, 'gradlew', 'gradlew.bat'):
    with urlopen(BASE + name, timeout=60) as response:
        data = response.read()
    if name == JAR and hashlib.sha256(data).hexdigest() != EXPECTED:
        raise RuntimeError('Nieprawidłowa suma kontrolna pliku Gradle Wrapper!')
    path = ROOT / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)
    if name == 'gradlew':
        path.chmod(0o755)
    print('Pobrano:', name)
print('Gotowe. Otwórz folder android w Android Studio.')
