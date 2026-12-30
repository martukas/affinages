"""Make a release of the pack. See README.md in this folder.

  python dev/release.py check 0.2.0     look at everything, change nothing
  python dev/release.py publish 0.2.0   make the release on GitHub (safe to run again if it stopped halfway)
  python dev/release.py live 0.2.0      give it to the players
"""
import glob, hashlib, json, os, re, shutil, subprocess, sys, tomllib, urllib.request, zipfile

REPO = 'martukas/affinages'
ADDRESS = f'https://raw.githubusercontent.com/{REPO}/live/pack.toml'
DOWNLOADS = f'https://github.com/{REPO}/releases/download'
# The updater goes to every player, so it is always exactly this one.
UPDATER = {
    'packwiz-installer-bootstrap.jar': ('https://github.com/packwiz/packwiz-installer-bootstrap/releases/download/v0.0.3/packwiz-installer-bootstrap.jar',
                                        'a8fbb24dc604278e97f4688e82d3d91a318b98efc08d5dbfcbcbcab6443d116c'),
    'packwiz-installer.jar': ('https://github.com/packwiz/packwiz-installer/releases/download/v0.5.14/packwiz-installer.jar',
                              'c9f646908d340d84773948a9a7d98bc1dae250d35e1016dc6e2b8459760b5598'),
}
# Prism runs this before every start of the game.
COMMAND = f'"$INST_JAVA" -jar packwiz-installer-bootstrap.jar --bootstrap-no-update --bootstrap-main-jar packwiz-installer.jar {ADDRESS}'
NOTES = '''Based on SevTech: Ages 3.2.3. What we changed, and why: [CHANGES.md](https://github.com/{repo}/blob/v{v}/CHANGES.md)

**New player:** in Prism, choose Add Instance, then Import, and give it `{zip}` from below. If you already have the pack, there is nothing to download here: it updates itself.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
'''

os.chdir(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
GH = shutil.which('gh') or r'C:\Program Files\GitHub CLI\gh.exe'
PACKWIZ = os.path.abspath('dev/tools/packwiz' + ('.exe' if os.name == 'nt' else ''))


def stop(why): sys.exit('STOPPED: ' + why)
def say(what): print('-', what, flush=True)
def sha(data): return hashlib.sha256(data).hexdigest()
def read(path): return open(path, 'rb').read()
def toml(path): return tomllib.loads(read(path).decode())


def run(*cmd, ok=False):
    r = subprocess.run(cmd, capture_output=True, text=True, encoding='utf8')
    if r.returncode and not ok: stop(f'{" ".join(cmd[:4])} ...: {(r.stderr or r.stdout).strip()}')
    return None if r.returncode else r.stdout.strip()


def fetch(url):
    try: return urllib.request.urlopen(url, timeout=60).read()
    except OSError as e: stop(f'cannot download {url}: {e}')


def remote(ref):
    """The commit a branch or tag has on GitHub, or None."""
    out = run('git', 'ls-remote', 'origin', ref)
    return out.split()[0] if out else None


def own_jars(v):
    """Our own jars that are new in this version: the mod list links to them under this release."""
    jars = {}
    for f in glob.glob('mods/*.pw.toml'):
        d = toml(f)['download']
        if d.get('url', '').startswith(f'{DOWNLOADS}/v{v}/'):
            jars[d['url'].rsplit('/', 1)[1]] = d['hash']
    return jars


def check(v):
    if not re.fullmatch(r'\d+\.\d+\.\d+', v): stop(f'"{v}" is not a version like 0.2.0')
    if not os.path.exists(PACKWIZ): stop(f'{PACKWIZ} is missing, see dev/README.md')
    run(GH, 'auth', 'status')
    if run('git', 'branch', '--show-current') != 'main': stop('not on main')
    if run('git', 'status', '--porcelain'): stop('there are uncommitted changes')
    run(PACKWIZ, 'refresh')
    if run('git', 'status', '--porcelain'):
        run('git', 'checkout', '--', 'index.toml', 'pack.toml')
        stop('the checksums are out of date: run "packwiz refresh" and commit')
    head, tag = run('git', 'rev-parse', 'HEAD'), remote(f'refs/tags/v{v}')
    if tag and tag != head: stop(f'v{v} is already published, from another commit')
    if remote('refs/heads/main') != head and not (toml('pack.toml')['version'] == v and run('git', 'log', '-1', '--format=%s') == f'Release {v}'):
        stop('main is not the same here and on GitHub: push or pull first')
    say('main is clean, pushed, and its checksums are right')
    for name, want in own_jars(v).items():
        path = f'dev/jars/{name}'
        if not os.path.exists(path): stop(f'{path} is missing')
        if sha(read(path)) != want: stop(f'{path} is not the file the mod list expects')
        say(f'to upload: {name}')
    for f in glob.glob('mods/*.pw.toml'):
        url = toml(f)['download'].get('url', '')
        old = re.match(re.escape(DOWNLOADS) + r'/v([\d.]+)/', url)
        if old and old[1] != v and sha(fetch(url)) != toml(f)['download']['hash']: stop(f'{url} is not the file the mod list expects')
    os.makedirs('dev/tools', exist_ok=True)
    for name, (url, want) in UPDATER.items():
        path = f'dev/tools/{name}'
        if not os.path.exists(path): open(path, 'wb').write(fetch(url))
        if sha(read(path)) != want: stop(f'{path} is not the updater we use')
    say('our earlier jars are still in place, and the updater is the right one')


def player_zip(exported, out):
    """packwiz's CurseForge zip, plus our icon, the updater and the setting that makes Prism run it."""
    setting = COMMAND.replace('"', '\\"')
    with zipfile.ZipFile(exported) as a, zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as b:
        b.writestr('manifest.json', a.read('manifest.json'))   # first: this is how Prism tells what kind of pack it is
        b.write('icon.png')   # Prism shows it for the instance
        b.writestr('instance.cfg', f'[General]\nConfigVersion=1.3\nInstanceType=OneSix\nOverrideCommands=true\nPreLaunchCommand="{setting}"\n')
        for i in a.infolist():
            if i.filename != 'manifest.json': b.writestr(i, a.read(i))
        for name in UPDATER: b.write(f'dev/tools/{name}', f'overrides/{name}')


def publish(v):
    check(v)
    if toml('pack.toml')['version'] != v:
        text, n = re.subn(rb'(?m)^version = "[^"]*"', f'version = "{v}"'.encode(), read('pack.toml'), count=1)
        if n != 1: stop('no version found in pack.toml')
        open('pack.toml', 'wb').write(text)
        run('git', 'commit', '-m', f'Release {v}', 'pack.toml')
    head = run('git', 'rev-parse', 'HEAD')
    if run('git', 'rev-parse', '-q', '--verify', f'refs/tags/v{v}', ok=True) is None: run('git', 'tag', f'v{v}')
    if run('git', 'rev-parse', f'v{v}') != head: stop(f'the tag v{v} here is not the newest commit')
    run('git', 'push', 'origin', 'main', f'v{v}')
    say(f'version set, tagged v{v}, pushed')

    zip_name = f'Affinages-{v}.zip'
    if run(GH, 'release', 'view', f'v{v}', '-R', REPO, ok=True) is None:
        trial = ['--prerelease'] if v.startswith('0.') else []
        run(GH, 'release', 'create', f'v{v}', '-R', REPO, '--verify-tag', '--title', v, '--notes', NOTES.format(repo=REPO, v=v, zip=zip_name), *trial)
    there = {a['name'] for a in json.loads(run(GH, 'release', 'view', f'v{v}', '-R', REPO, '--json', 'assets'))['assets']}
    for name in own_jars(v):
        if name not in there: run(GH, 'release', 'upload', f'v{v}', f'dev/jars/{name}', '-R', REPO)
    for name, want in own_jars(v).items():
        if sha(fetch(f'{DOWNLOADS}/v{v}/{name}')) != want: stop(f'{name} on GitHub is not the file we uploaded')
    say('release made, our jars uploaded and checked')

    if zip_name not in there:
        os.makedirs('dev/build', exist_ok=True)
        run(PACKWIZ, '-y', 'curseforge', 'export', '-o', os.path.abspath('dev/build/exported.zip'))
        player_zip('dev/build/exported.zip', f'dev/build/{zip_name}')
        run(GH, 'release', 'upload', f'v{v}', f'dev/build/{zip_name}', '-R', REPO)
        if sha(fetch(f'{DOWNLOADS}/v{v}/{zip_name}')) != sha(read(f'dev/build/{zip_name}')): stop(f'{zip_name} on GitHub is not the file we uploaded')
    say(f'{zip_name} uploaded and checked')
    print(f'\nDone: https://github.com/{REPO}/releases/tag/v{v}\nPlayers do not have it yet: python dev/release.py live {v}')


def live(v):
    commit = remote(f'refs/tags/v{v}')
    if not commit: stop(f'v{v} is not published')
    run('git', 'fetch', 'origin', 'tag', f'v{v}')
    run('git', 'push', '--force', 'origin', f'{commit}:refs/heads/live')   # force: going back to an older version is allowed
    say(f'live is now {v}: players get it the next time they press Play (GitHub may take a few minutes)')


if __name__ == '__main__':
    what = {'check': check, 'publish': publish, 'live': live}
    if len(sys.argv) != 3 or sys.argv[1] not in what: sys.exit(__doc__)
    what[sys.argv[1]](sys.argv[2])
