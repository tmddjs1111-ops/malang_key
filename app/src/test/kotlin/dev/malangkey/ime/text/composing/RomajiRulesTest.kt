/*
 * Copyright (C) 2026 The MalangKey Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.malangkey.ime.text.composing

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The romaji table the Japanese [Romaji QWERTY] subtype really uses (org.florisboard.composers:romaji). */
private val romaji: WithRules by lazy {
    val path = "src/main/assets/ime/keyboard/org.florisboard.composers/extension.json"
    val file = listOf(File(path), File("app/$path")).first { it.exists() }
    val composer = Json.parseToJsonElement(file.readText()).jsonObject.getValue("composers").jsonArray
        .map { it.jsonObject }
        .first { it["id"]?.jsonPrimitive?.content == "romaji" }
    val rules = composer.getValue("rules").jsonObject.mapValues { it.value.jsonPrimitive.content }
    WithRules("romaji", "Romaji", rules)
}

/** Types [keys] one by one the way the editor does: each key sees the last few characters before it. */
private fun type(keys: String): String {
    var text = ""
    for (key in keys) {
        val (remove, insert) = romaji.getActions(text.takeLast(romaji.toRead), key.toString(), null)
        text = text.dropLast(remove) + insert
    }
    return text
}

class RomajiRulesTest : FunSpec({
    test("n before a consonant becomes ん") {
        type("komento").shouldBe("こめんと")
        type("kanji").shouldBe("かんじ")
        type("sensei").shouldBe("せんせい")
        type("shinkansen").shouldBe("しんかんせn")
    }

    test("n before punctuation becomes ん") {
        type("ramen!").shouldBe("らめん!")
        type("hon。").shouldBe("ほん。")
    }

    test("n followed by a vowel or y still makes な行 and にゃ") {
        type("nani").shouldBe("なに")
        type("nyanko").shouldBe("にゃんこ")
    }

    test("nn still gives ん") {
        type("konnnichiha").shouldBe("こんにちは")
    }

    test("a doubled consonant still gives っ") {
        type("kitte").shouldBe("きって")
    }
})
