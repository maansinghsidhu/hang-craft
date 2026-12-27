# プライバシーポリシー — HangCraft (`com.northfield.hangcraft`)

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh)  
**登録住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス:** maanindersinghsidhu@gmail.com  
**オンラインポリシー URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. オフラインファーストおよびゼロトラッキングのコミットメント
HangCraft は、ギャラリーウォールの測定、57インチのアイレベル中心線合わせ、ソートゥース/ワイヤー/Dリングのネイル座標計算、および設計図の共有を、**広告 SDK なし**かつ**第三者の行動分析なし**で、**100% オフライン**で実行できるように構築されています。

## 2. デバイス権限とフォトピッカー
- **カメラ (`android.permission.CAMERA`):** オプションのライブ CameraX 壁背景を光学スケール校正のために有効にした場合にのみ排他的に使用されます。カメラフレームは揮発性のデバイスメモリ内に厳重に保持され、記録やアップロードが行われることはありません。
- **Android フォトピッカー &amp; シェアターゲット:** HangCraft に選択または共有されたアートワーク写真は、スコープ付き Android コンテンツ URI を介してアクセスされ、デバイス上にローカルに保持されます。

## 3. オプションの Pro クラウド機能
- **Google Play billing:** サブスクリプションおよびライフタイムのロック解除は、Google Playによって直接処理されます。HangCraft がお客様の支払いカードの詳細を収集または保存することは一切ありません。
- **オプションの Google サインイン &amp; クラウド Firestore 同期:** スタジオ設定と同期内で明示的にサインインした場合にのみ、保存された壁レイアウトプロジェクトが転送時に暗号化され、プライベートなテナント分離された Firestore ワークスペース（`fleet-02-maani` / データベース `hang-craft`）に保存されるため、ご自身のデバイス間でバックアップと復元を行うことができます。
- **オプションの Gemini 2.5 Flash ウォールキュレーター (Pro):** 「壁を批評」または「部屋の写真を分析」を明示的にタップした場合にのみ、選択された壁の寸法とオプションの部屋の写真が、レイアウトとマットの推奨を返す目的でのみ、Firebase AI Logic を経由して Google Gemini に送信されます。

## 4. データの保持と削除
すべてのローカルウォールプロジェクトはデバイス内のプライベートな Room データベースに保存されており、いつでも削除したり JSON としてエクスポートしたりできます。オプションのクラウド同期された壁レコードの削除をリクエストするには、`maanindersinghsidhu@gmail.com` までメールでお問い合わせください。
