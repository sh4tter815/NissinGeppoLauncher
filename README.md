# 🌅 日進月歩ランチャー

<p align="center">
  <img src="images/top.jpg" width="100%">
</p>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%2B-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 🎯 コンセプト

今までのランチャーでありがちな「漢字やカタカナが五十音順に正常に分類・インデックスされない」という問題を解決するために開発された、日本語話者向けに特化したランチャーです。
片手操作を楽に行えてかっちょいい"円盤UI"を開発しました。

> **🤖 開発背景について**
> 制作者は **Kotlinの知識が全くありません**。本アプリのコードのすべては、GeminiとMuseの対話を通じて生成・構築されています。

---

## 📥 インストール方法

本アプリのAPKファイルは、GitHubの **Releases** ページからダウンロード。

1. [Releases ページ](https://github.com/sh4tter815/NissinGeppoLauncher/releases)へアクセス
2. 最新のリリースからAPKダウンロードします。
3. Android端末でAPKファイルを開き、インストールしてください。
   *(※「提供元不明のアプリ」のインストール許可が必要な場合があります)*
   詳細なインストール方法は、同アカウントのリポジトリ「日進月歩ミュージック」を参照してください
   （こちらのreadmeの更新が放置されています）

---

## ✨ 主な特徴

- **🌀 日本語インデックス**
  - 漢字に読み仮名を登録することで、五十音順やアルファベット順で素早くアクセス可能。新しいバージョンであれば形態素解析が入ってるのである程度自動で登録されます
  - アプリの「よみがな変更」や「検索用別名の追加」で、独自の読み方でも素早く検索可能。

- **🎵 ミュージックウィジェット（こちらは「日進月歩ミュージック」への機能の移行に伴い、併用が必須になりました。利用には2つともインストールしてください）**
  - 再生中の音楽やアルバムアートを音楽ディスク（レコード盤など）でスタイリッシュに表示。
    
- **📁 フォルダ管理**
  - SNSやツールなど、用途に応じたフォルダ作成と整理が可能。

- **🔒 非表示機能**
  - 非表示設定したアプリをPINコードでしっかり保護。
    
- **🎨 高度なカスタマイズ性**
  - 壁紙、アクセントカラー、フォント（カスタムフォント対応）のカスタマイズ。

---

## 📱 スクリーンショット
↓こちらの画像古いバージョンのものなので、今度差し替えます

|            ホーム画面 / ウィジェット            |            アプリ検索・インデックス             |              フォルダ & 編集モード              |
|:-----------------------------------------------:|:-----------------------------------------------:|:-----------------------------------------------:|
| <img src="images/screenshot_1.jpg" width="240"> | <img src="images/screenshot_2.jpg" width="240"> | <img src="images/screenshot_3.jpg" width="240"> |

|           アプリメニュー・オプション            |                 設定メイン画面                  |          ロック解除画面 (PIN/ダイヤル)          |
|:-----------------------------------------------:|:-----------------------------------------------:|:-----------------------------------------------:|
| <img src="images/screenshot_4.jpg" width="240"> | <img src="images/screenshot_5.jpg" width="240"> | <img src="images/screenshot_6.jpg" width="240"> |

|                外観・テーマ設定                 |                  フォント変更                   |
|:-----------------------------------------------:|:-----------------------------------------------:|
| <img src="images/screenshot_7.jpg" width="240"> | <img src="images/screenshot_8.jpg" width="240"> |

---

## 🛠️ 技術スタック

- **言語**: [Kotlin](https://kotlinlang.org/)
- **UI フレームワーク**: [Jetpack Compose](https://developer.android.com/jetpack/compose) / Material 3
- **非同期処理**: Kotlin Coroutines & Flow
- **CI/CD**: GitHub Actions (`build-apk.yml`)

---

## 💻 開発者向けビルド方法 (ソースコードからビルドする場合)

```bash
# リポジトリのクローン
git clone https://github.com/USERNAME/NisshinGeppoLauncher.git
cd NisshinGeppoLauncher

# デバッグAPKのビルド
./gradlew assembleDebug
```
ビルドされたAPKは `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

---

## 🐛 バグ報告・ご要望について

本アプリはAI（GeminiやMuse）を活用して開発されているため、予期せぬバグや改善点が含まれている可能性があります。
不具合の報告や新しい機能のアイデア、改善案などがございましたら、ぜひお気軽に [GitHub Issues](https://github.com/USERNAME/NisshinGeppoLauncher/issues) までご投稿ください！

---

## 📄 ライセンス
このプロジェクトは [MIT License](LICENSE) の下で公開されています。オープンソースで誰でも使えるようにしたいので、特許は取らないでください。
