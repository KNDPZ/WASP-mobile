#!/usr/bin/env python3
"""Prevent regression of AndroidKeyStore's caller-provided-IV rejection.

The runnable Java test exercises the exact codec on the JVM; this check ensures
Android's actual offline download/read path delegates to that same codec.
"""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
java = root / 'app/src/main/java/online/playy/waspslate'
store = (java / 'OfflineMusicStore.java').read_text()
codec = (java / 'OfflineGcmBlocks.java').read_text()
shell = (root / 'tests/run-tests.sh').read_text()
gradle = (root / 'app/build.gradle').read_text()

assert "versionName '0.4.25'" in gradle and 'versionCode 30' in gradle
assert 'OfflineGcmBlocks.write(out,key,id,index,plain,len)' in store
assert 'OfflineGcmBlocks.read(file,key,uid,index)' in store
assert 'AndroidKeyStore' in store
assert '.setRandomizedEncryptionRequired(false)' not in store
assert '.setRandomizedEncryptionRequired(false)' not in codec
assert 'cipher.init(Cipher.ENCRYPT_MODE, key);' in codec
assert 'byte[] iv = cipher.getIV();' in codec
assert 'cipher.init(Cipher.ENCRYPT_MODE, key,' not in codec
assert 'new GCMParameterSpec(128, iv)' in codec
assert 'cipher.updateAAD((uid + ":" + index)' in codec
assert 'output.writeInt(length)' in codec and 'output.write(iv)' in codec
assert 'output.write(encrypted)' in codec
assert 'OfflineGcmBlocksTest.java' in shell
assert (root / 'tests/OfflineGcmBlocksTest.java').is_file()
print('PASS: Keystore-generated IV, preserved block format/AAD, and executable codec regression')
