/*
 * Copyright (C) 2026 The MalangKey Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.malangkey.ime.input
import dev.malangkey.R

/** 키 소리 종류. [label]은 설정 화면에 보이는 이름이다. 순서가 곧 화면의 순서다. */
enum class KeySoundStyle(@androidx.annotation.StringRes val label: Int) {
    CLICK(R.string.mk_sound_click),
    MALANG(R.string.mk_sound_malang),
    TYPEWRITER(R.string.mk_sound_typewriter),
    MECHANICAL(R.string.mk_sound_mechanical),
    SOFT(R.string.mk_sound_soft),
    DROP(R.string.mk_sound_drop),
    WOOD(R.string.mk_sound_wood),
    MARIMBA(R.string.mk_sound_marimba),
    RETRO(R.string.mk_sound_retro),
    TICK(R.string.mk_sound_tick),
}
