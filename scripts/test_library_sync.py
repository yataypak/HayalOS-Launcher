import unittest
from pathlib import Path

ROOT=Path('app/src/main/java/com/hayalos/launcher')
class LibrarySync(unittest.TestCase):
    def test_room_is_a_serialized_mirror_not_a_stale_state_override(self):
        model=(ROOT/'Model.kt').read_text().split('class Store(',1)[1].split('private val videoKeys',1)[0]
        self.assertTrue('Channel<List<AppUsageEntity>>(Channel.CONFLATED)' in model)
        self.assertTrue('if (!p.getBoolean(LIBRARY_STATE_INITIALIZED, false))' in model)
        self.assertTrue('dao.replaceAll(rows)' in model)
        self.assertTrue('p.edit().putBoolean(LIBRARY_STATE_INITIALIZED, true)' in model)
    def test_mirror_replacement_is_atomic_and_deletes_stale_rows(self):
        repo=(ROOT/'Repository.kt').read_text()
        self.assertTrue('@Transaction\n    suspend fun replaceAll(items: List<AppUsageEntity>)' in repo)
        self.assertTrue('clear()\n        if (items.isNotEmpty()) upsertAll(items)' in repo)
    def test_isolated_ui_stores_do_not_write_shared_database(self):
        for p in Path('app/src/androidTest/java/com/hayalos/launcher').glob('*.kt'):
            self.assertNotIn('Store(prefs, context)',p.read_text(),str(p))
if __name__=='__main__':unittest.main()
