package com.fungalrisk.monitor.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.fungalrisk.monitor.R
import com.fungalrisk.monitor.databinding.FragmentChatBinding
import com.fungalrisk.monitor.ui.adapter.ChatAdapter
import com.fungalrisk.monitor.ui.viewmodel.MainViewModel
import com.fungalrisk.monitor.util.ConfigManager
import java.util.*

class ChatFragment : Fragment(), TextToSpeech.OnInitListener {
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by activityViewModels()
    private val chatAdapter = ChatAdapter { text -> speakOut(text, force = true) }
    private var tts: TextToSpeech? = null
    private var isMuted = false
    private var lastSpokenMessageId: Int = -1

    private val speechResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText: String? =
                result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).let { results ->
                    results?.get(0)
                }
            spokenText?.let {
                binding.etMessage.setText(it)
                viewModel.sendMessage(it)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        tts = TextToSpeech(requireContext(), this)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvChat.adapter = chatAdapter
        
        isMuted = ConfigManager.isAiMuted(requireContext())
        updateMuteIcon()

        binding.btnMute.setOnClickListener {
            isMuted = !isMuted
            ConfigManager.saveMuteState(requireContext(), isMuted)
            updateMuteIcon()
            if (isMuted) tts?.stop()
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(text)
                binding.etMessage.setText("")
            }
        }

        binding.btnMic.setOnClickListener {
            startSpeechToText()
        }

        viewModel.chatMessages.observe(viewLifecycleOwner) { messages ->
            chatAdapter.submitList(messages)
            if (messages.isNotEmpty()) {
                binding.rvChat.smoothScrollToPosition(messages.size - 1)
                
                val lastIdx = messages.size - 1
                val lastMessage = messages[lastIdx]
                
                // Only speak if it's an AI message AND we haven't spoken this specific index yet
                if (!lastMessage.isUser && lastSpokenMessageId != lastIdx) {
                    speakOut(lastMessage.content)
                    lastSpokenMessageId = lastIdx
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.chatLoading.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }

    private fun updateMuteIcon() {
        val icon = if (isMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up
        binding.btnMute.setImageResource(icon)
    }

    private fun startSpeechToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "How can I help you?")
        }
        try {
            speechResultLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Speech to Text not supported", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.getDefault()
        }
    }

    private fun speakOut(text: String, force: Boolean = false) {
        if (!isMuted || force) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tts?.stop()
        tts?.shutdown()
        _binding = null
    }
}
