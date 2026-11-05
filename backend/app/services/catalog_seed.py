"""Curated Quiet Luxury fashion editorial catalog seeder across all 7 categories:
tops, shirts, jackets, dresses, pants, skirts, outfits."""

from __future__ import annotations

import json
import sqlite3
from pathlib import Path
from typing import Any

from app.config import Settings, get_settings
from app.database import db_session, utc_now_iso
from app.services.image_processing import render_editorial_garment_card

CURATED_GARMENTS: list[dict[str, Any]] = [
    {
        "garment_id": "grm_cashmere_crew_ivory",
        "brand": "ATELIER VALE",
        "category": "tops",
        "gender": "women",
        "localized_titles": {
            "en": "Brushed Cashmere Crewneck Knit",
            "az": "Fırçalanmış Kaşmir Dairəvi Yaxa Trikotaj",
            "tr": "Fırçalanmış Kaşmir Bisiklet Yaka Triko",
            "ru": "Джемпер из чесаного кашемира с круглым вырезом",
        },
        "localized_descriptions": {
            "en": "Spun from Grade-A Inner Mongolian cashmere with a relaxed drop shoulder and ribbed architectural cuffs.",
            "az": "A dərəcəli Daxili Monqolustan kaşmirindən toxunmuş, rahat aşağı çiyinli və memari manjetli sviter.",
            "tr": "A sınıfı İç Moğolistan kaşmirinden üretilmiş, düşük omuzlu ve nervürlü manşetli triko.",
            "ru": "Свитер из кашемира класса А со спущенной линией плеча и фактурными манжетами.",
        },
        "fabric_composition": "100% Grade-A Mulberry Cashmere (12-gauge knit)",
        "fit_notes": "Relaxed architectural drape. True to size; size down for a closer silhouette.",
        "color_name": "Warm Alabaster",
        "color_hex": "#EAE4DC",
        "editorial_tag": "Quiet Luxury Essentials",
        "price_display": "$490",
    },
    {
        "garment_id": "grm_merino_polo_espresso",
        "brand": "MAISON SORA",
        "category": "tops",
        "gender": "men",
        "localized_titles": {
            "en": "Fine-Gauge Merino Knit Polo",
            "az": "İncə Toxunuşlu Merinos Trikotaj Polo",
            "tr": "İnce Örgü Merinos Triko Polo",
            "ru": "Трикотажное поло из тонкой мериносовой шерсти",
        },
        "localized_descriptions": {
            "en": "Extra-fine 18-gauge Italian merino wool polo with a buttonless open Johnny collar and clean hem.",
            "az": "Düyməsiz açıq yaxalı və təmiz ətəkli, 18 kalibrli İtalyan merinos yunundan hazırlanmış polo.",
            "tr": "Düğmesiz açık yakalı ve temiz etek uçlu, 18 numara İtalyan merinos yünü polo.",
            "ru": "Поло из тончайшей итальянской мериносовой шерсти с открытым воротником без пуговиц.",
        },
        "fabric_composition": "100% Extra-Fine Zegna Baruffa Merino Wool",
        "fit_notes": "Tailored athletic cut through chest and shoulders.",
        "color_name": "Deep Espresso",
        "color_hex": "#3B2F2A",
        "editorial_tag": "Milanese Tailoring",
        "price_display": "$360",
    },
    {
        "garment_id": "grm_poplin_shirt_ecru",
        "brand": "STUDIO KAVAN",
        "category": "shirts",
        "gender": "unisex",
        "localized_titles": {
            "en": "Crisp Organic Poplin Atelier Shirt",
            "az": "Orqanik Poplin Atelye Köynəyi",
            "tr": "Organik Poplin Atölye Gömleği",
            "ru": "Рубашка ателье из плотного органического поплина",
        },
        "localized_descriptions": {
            "en": "High-density Italian cotton poplin shirt featuring mother-of-pearl buttons, concealed placket, and elongated cuffs.",
            "az": "Sədəf düymələr, gizli planka və uzadılmış manjetlərlə yüksək sıxlıqlı İtalyan pambıq poplin köynək.",
            "tr": "Sedef düğmeli, gizli patlı ve uzun manşetli yüksek yoğunluklu İtalyan pamuk poplin gömlek.",
            "ru": "Рубашка из плотного итальянского хлопкового поплина с перламутровыми пуговицами и супатной застежкой.",
        },
        "fabric_composition": "100% Organic Long-Staple Cotton Poplin",
        "fit_notes": "Structured oversized studio silhouette.",
        "color_name": "Raw Ecru",
        "color_hex": "#F1ECE1",
        "editorial_tag": "Capsule Wardrobe",
        "price_display": "$320",
    },
    {
        "garment_id": "grm_silk_shirt_slate",
        "brand": "AURELIA MILANO",
        "category": "shirts",
        "gender": "women",
        "localized_titles": {
            "en": "Sandwashed Mulberry Silk Blouse",
            "az": "Qumla Yuyulmuş Tut İpəyi Bluz",
            "tr": "Kum Yıkamalı Dut İpeği Bluz",
            "ru": "Блуза из песочного шелка малберри",
        },
        "localized_descriptions": {
            "en": "Fluid 22-momme Como silk crepe de chine blouse with softly pleated shoulders and matte luster.",
            "az": "Yumşaq büzməli çiyinləri və tutqun parıltısı olan axıcı 22-momme Komo ipək bluz.",
            "tr": "Yumuşak pilili omuzlu ve mat ışıltılı, akışkan 22-momme Como ipek krep döşin bluz.",
            "ru": "Струящаяся блуза из шелкового крепдешина Комо плотностью 22 момми с матовым блеском.",
        },
        "fabric_composition": "100% 22-Momme Mulberry Silk Crepe de Chine",
        "fit_notes": "Fluid drape across the collarbone and torso.",
        "color_name": "Slate Blue-Grey",
        "color_hex": "#5E6B73",
        "editorial_tag": "Evening Editorial",
        "price_display": "$440",
    },
    {
        "garment_id": "grm_wool_blazer_charcoal",
        "brand": "ATELIER VALE",
        "category": "jackets",
        "gender": "unisex",
        "localized_titles": {
            "en": "Double-Breasted Virgin Wool Blazer",
            "az": "İki Sıra Düyməli Xalis Yun Bleyzer",
            "tr": "Kruvasan Kesim Saf Yün Blazer Ceket",
            "ru": "Двубортный блейзер из чистой шерсти",
        },
        "localized_descriptions": {
            "en": "Full-canvas tailored blazer in Biella virgin wool hopsack with peak lapels and horn buttons.",
            "az": "Biella xalis yunundan hazırlanmış, iti yaxalı və buynuz düyməli tam kətan bleyzer.",
            "tr": "Kırlangıç yakalı ve boynuz düğmeli, Biella saf yününden tam kanvas blazer ceket.",
            "ru": "Блейзер полной бортовки из чистой шерсти Биелла с заостренными лацканами и роговыми пуговицами.",
        },
        "fabric_composition": "100% Super 130s Virgin Wool; Cupro Bemberg Lining",
        "fit_notes": "Architectural shoulder with a softly cinched waist.",
        "color_name": "Obsidian Charcoal",
        "color_hex": "#2A2B2E",
        "editorial_tag": "Signature Tailoring",
        "price_display": "$1,150",
    },
    {
        "garment_id": "grm_trench_coat_taupe",
        "brand": "MAISON SORA",
        "category": "jackets",
        "gender": "women",
        "localized_titles": {
            "en": "Belted Gabardine Atelier Trench",
            "az": "Kəmərli Qabardin Atelye Trençkot",
            "tr": "Kemerli Gabardin Atölye Trençkot",
            "ru": "Тренчкот ателье из габардина с поясом",
        },
        "localized_descriptions": {
            "en": "Water-repellent triple-weave cotton gabardine coat with storm flap and sculptural raglan sleeves.",
            "az": "Su keçirməyən üçqat toxunuşlu pambıq qabardin palto, fırtına klapanı və reqlan qollarla.",
            "tr": "Su itici üçlü dokuma pamuk gabardin, fırtına kapaklı ve reglan kollu trençkot.",
            "ru": "Водоотталкивающий тренч из хлопкового габардина тройного плетения с рукавами реглан.",
        },
        "fabric_composition": "100% Compact Twill Cotton Gabardine",
        "fit_notes": "Generous layering volume; cinch waist belt for defined proportions.",
        "color_name": "Warm Taupe",
        "color_hex": "#9C8E7E",
        "editorial_tag": "Outerwear Icons",
        "price_display": "$1,380",
    },
    {
        "garment_id": "grm_silk_midi_dress_champagne",
        "brand": "AURELIA MILANO",
        "category": "dresses",
        "gender": "women",
        "localized_titles": {
            "en": "Bias-Cut Heavy Silk Midi Dress",
            "az": "Çəpinə Kəsilmiş Ağır İpək Midi Don",
            "tr": "Verev Kesim Ağır İpek Midi Elbise",
            "ru": "Платье миди косого кроя из плотного шелка",
        },
        "localized_descriptions": {
            "en": "Cut on a 45-degree bias from heavy 30-momme silk satin that skims the silhouette with liquid movement.",
            "az": "45 dərəcə çəpinə kəsilmiş 30-momme ağır ipək atlasdan hazırlanmış, bədən quruluşunu zərif vurğulayan don.",
            "tr": "45 derece verev kesimli, 30-momme ağır ipek satenden üretilmiş akışkan midi elbise.",
            "ru": "Платье, скроенное по косой из плотного шелкового атласа 30 момми с эффектом жидкого шелка.",
        },
        "fabric_composition": "100% 30-Momme Mulberry Silk Satin",
        "fit_notes": "Bias cut adapts naturally to body contours without clinging.",
        "color_name": "Warm Champagne",
        "color_hex": "#DFC9B4",
        "editorial_tag": "Soirée Collection",
        "price_display": "$890",
    },
    {
        "garment_id": "grm_pleated_trouser_sand",
        "brand": "STUDIO KAVAN",
        "category": "pants",
        "gender": "unisex",
        "localized_titles": {
            "en": "Double-Pleated Wide-Leg Wool Trousers",
            "az": "İkiqat Büzməli Geniş Balaq Yun Şalvar",
            "tr": "Çift Pilili Geniş Paça Yün Pantolon",
            "ru": "Широкие шерстяные брюки с двумя защипами",
        },
        "localized_descriptions": {
            "en": "High-rise tailored trousers in tropical-weight virgin wool featuring deep front pleats and full-length leg drape.",
            "az": "Tropik çəkili xalis yundan hazırlanmış, dərin ön büzməli yüksək bel şalvar.",
            "tr": "Tropikal ağırlıkta saf yünden üretilmiş, derin ön pilili yüksek bel geniş paça pantolon.",
            "ru": "Брюки с высокой посадкой из тонкой тропической шерсти с глубокими защипами.",
        },
        "fabric_composition": "100% Tropical Virgin Wool (240gsm)",
        "fit_notes": "High-waisted fit with elongated wide-leg silhouette.",
        "color_name": "Dune Sand",
        "color_hex": "#C7BAA8",
        "editorial_tag": "Architectural Drape",
        "price_display": "$540",
    },
    {
        "garment_id": "grm_midi_skirt_olive",
        "brand": "ATELIER VALE",
        "category": "skirts",
        "gender": "women",
        "localized_titles": {
            "en": "Sculpted A-Line Linen-Silk Midi Skirt",
            "az": "A-Siluetli Kətan-İpək Midi Ətək",
            "tr": "Heykelsi A-Kesim Keten-İpek Midi Etek",
            "ru": "Юбка миди А-силуэта из льна и шелка",
        },
        "localized_descriptions": {
            "en": "Architectural A-line midi skirt woven from Belgian flax linen and raw silk with concealed side zip.",
            "az": "Belçika kətanı və xam ipəkdən toxunmuş, gizli yan zəncirbəndli memari A-siluetli midi ətək.",
            "tr": "Belçika keteni ve ham ipekten dokunmuş, gizli yan fermuarlı A-kesim midi etek.",
            "ru": "Структурная юбка миди А-силуэта из бельгийского льна и дикого шелка со скрытой молнией.",
        },
        "fabric_composition": "65% Belgian Linen, 35% Mulberry Silk",
        "fit_notes": "Sits at natural waist with structured flare through the hem.",
        "color_name": "Muted Olive",
        "color_hex": "#626654",
        "editorial_tag": "Resort Atelier",
        "price_display": "$480",
    },
    {
        "garment_id": "grm_monochrome_ensemble_stone",
        "brand": "MAISON SORA",
        "category": "outfits",
        "gender": "unisex",
        "localized_titles": {
            "en": "Monochrome Cashmere & Wool Atelier Set",
            "az": "Monoxrom Kaşmir və Yun Atelye Dəsti",
            "tr": "Monokrom Kaşmir ve Yün Atölye Takımı",
            "ru": "Монохромный комплект ателье из кашемира и шерсти",
        },
        "localized_descriptions": {
            "en": "Coordinated full-look pairing a structured cashmere overshirt with matching pleated virgin wool trousers.",
            "az": "Strukturlu kaşmir üst köynəyi və uyğun büzməli xalis yun şalvarı birləşdirən tam образ.",
            "tr": "Yapılandırılmış kaşmir üst gömlek ile uyumlu pilili saf yün pantolonu birleştiren tam takım.",
            "ru": "Полный образ, сочетающий структурную кашемировую рубашку-жакет и брюки со складками.",
        },
        "fabric_composition": "70% Virgin Wool, 30% Cashmere",
        "fit_notes": "Complete head-to-toe editorial look calibrated for full-body try-on.",
        "color_name": "Travertine Stone",
        "color_hex": "#B7ADA1",
        "editorial_tag": "Complete Runway Look",
        "price_display": "$1,490",
    },
]


def seed_curated_catalog(settings: Settings | None = None) -> None:
    """Seed the SQLite garments table and render studio flat-lay images if missing."""
    cfg = settings or get_settings()
    cfg.ensure_directories()
    catalog_dir = cfg.storage_dir / "catalog"

    with db_session(cfg.database_path) as conn:
        now = utc_now_iso()
        for item in CURATED_GARMENTS:
            gid = item["garment_id"]
            img_rel = f"catalog/{gid}.jpg"
            thumb_rel = f"catalog/{gid}_thumb.jpg"
            img_abs = catalog_dir / f"{gid}.jpg"
            thumb_abs = catalog_dir / f"{gid}_thumb.jpg"

            render_editorial_garment_card(
                dest_image_path=img_abs,
                dest_thumb_path=thumb_abs,
                category=item["category"],
                color_hex=item["color_hex"],
                brand=item["brand"],
                title=item["localized_titles"]["en"],
            )

            existing = conn.execute(
                "SELECT garment_id FROM garments WHERE garment_id = ?", (gid,)
            ).fetchone()
            if existing is None:
                conn.execute(
                    """
                    INSERT INTO garments (
                        garment_id, owner_user_id, brand, category, gender,
                        localized_titles_json, localized_descriptions_json,
                        fabric_composition, fit_notes, color_name, color_hex,
                        image_path, thumbnail_path, editorial_tag, price_display,
                        is_custom_upload, width, height, aspect_ratio, created_at
                    ) VALUES (?, NULL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 900, 1200, 0.75, ?)
                    """,
                    (
                        gid,
                        item["brand"],
                        item["category"],
                        item["gender"],
                        json.dumps(item["localized_titles"], ensure_ascii=False),
                        json.dumps(item["localized_descriptions"], ensure_ascii=False),
                        item["fabric_composition"],
                        item["fit_notes"],
                        item["color_name"],
                        item["color_hex"],
                        img_rel,
                        thumb_rel,
                        item["editorial_tag"],
                        item["price_display"],
                        now,
                    ),
                )
