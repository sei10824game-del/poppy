# 引き継ぎメモ (Poppy Playtime mod)

ブランチ: `claude/admiring-rubin-3jkkb7` (リポジトリ `sei10824game-del/poppy`)。ビルド済み jar: `dist/poppyplaytime-1.0.0.jar`。仕組みの詳細は `DEV_GUIDE.md` の「Canon pipeline」「Dev tools」。

## 始め方 (ローカルPC)
```bash
git clone https://github.com/sei10824game-del/poppy && cd poppy && git checkout claude/admiring-rubin-3jkkb7
./gradlew build            # Windows: gradlew.bat build  (Java 17)
```
- 起動確認: `./gradlew runClient`。データ生成: `./gradlew runData`。ゲームテスト: `./gradlew runGameTestServer` (最後に `All 1 required tests passed`)。
- 撮影/回帰テスト (`tools/shot.sh`, `tools/qa.sh`) は Linux + Xvfb 前提。Windows では runClient で目視。

## 現状 (72体 + Huggy)
- 全キャラを原作名・原作に近いモデルに作り直し済み。名前/ID対応は `wip/Batch*.java`、モデルは `wip/Canon*.java` / `BatchH.java`。**編集は `wip/` 側を正とし `src/main/java/com/poppy/mod/creature/` へコピーする運用** (`cp wip/*.java src/main/java/com/poppy/mod/creature/`)。コピー後に必ずビルド。
- 実装済み: 角丸メッシュ+接触影+つや+多層の毛(`client/Rig`,`Mesh`)、足が滑らない歩行・膝/肘・揺れもの・接地補正(`client/Motion`,`Anim`)、足音/土煙/画面揺れ、段差越え、ボス激昂(体力半分以下)、顔デカール(+瞬き/ダメージ/攻撃で口)、汚れ(Nightmare)、発光目、待機の揺れ(四肢含む)、キャラ別の歩き方、攻撃セット+振り付け、体力/攻撃力バランス、ドロップ、Nightmare夜限定スポーン、出現/死亡演出、遠距離は細部を省略(LOD)、敵対切替(遠い標的→近い敵/攻撃者)。
- 見た目確認の基準画像: `tools/qa/baseline/` (描画刷新後に取り直し済み)。`tools/qa.sh` 1回の起動で全キャラを比較。

## 未完・要確認
1. **動きの参考映像が未確認**: YouTube/ニコニコの動画本体はクラウド環境から取得不可(YouTubeはBot判定、ニコニコは403)。archive.org は取得可だが原作の動きの映像なし。ローカルPCのブラウザで次の動画を見て、歩き・追跡・攻撃の姿勢をスクショ→`wip/Canon7.java` の振り付け、`wip/Canon.java` の `balance()` (gaitSpeed/gaitAmp) を調整する:
   - Huggy 追跡: https://www.youtube.com/watch?v=TDjEpWobn9k , https://www.youtube.com/watch?v=fISBQnXLYVg
   - Mommy Long Legs ボス戦: https://www.youtube.com/watch?v=o8nlq5KGuu4
   - Nightmare Critters ジャンプスケア: https://www.youtube.com/watch?v=257tTExpozU
   - 全ボス(Ch2): https://www.youtube.com/watch?v=HnW6BRG2xxc
2. ゲーム内プレイ未確認: 体力/攻撃力、ドロップ量、揺れの振れ幅、出現演出、夜限定スポーン。
3. 表情切替未対応: Outimals(✕ボタン目)、Glowby、Boogie Bot、Prototype(通常)。
4. Bubba の口の比率が原作よりやや小さい。Mama Long Legs は原作画像が取れず Mommy 流用。Mini Plush は Mini Huggy 流用。
5. 質感は共通アトラス+色。キャラ専用の手描きテクスチャは未着手。
6. 原作の声は未収録(バニラ音の流用)。音声ファイルがあれば `PoppyMob` の getAmbient/Hurt/Death を差し替え。

## 注意
- jar を更新するときは `./gradlew build` 後に `cp build/libs/poppyplaytime-1.0.0.jar dist/`。
- 質感アトラスは `tools/gen_materials.py` で再生成できる。デカールの生成スクリプトはリポジトリ外。デカール PNG は `src/main/resources/assets/poppyplaytime/textures/entity/decal/` に出力済み (差し替え可)。
- 参考画像は Poppy Playtime wiki (poppy-playtime.fandom.com) の `api.php?action=query&prop=pageimages` で取得できる。
