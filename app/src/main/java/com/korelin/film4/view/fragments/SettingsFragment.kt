package com.korelin.film4.view.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.korelin.film4.R
import com.korelin.film4.databinding.FragmentSettingsBinding
import com.korelin.film4.utils.AnimationHelper
import com.korelin.film4.viewmodel.SettingsFragmentViewModel

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel by lazy {
        ViewModelProvider.NewInstanceFactory().create(SettingsFragmentViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Подключаем анимации и передаем номер позиции у кнопки в нижнем меню
        AnimationHelper.performFragmentCircularRevealAnimation(
            binding.settingsFragmentRoot,
            requireActivity(),
            5
        )

        // Слушаем, какой у нас сейчас выбран вариант в настройках
        viewModel.categoryPropertyLiveData.observe(viewLifecycleOwner, Observer { category ->
            when (category) {
                SettingsFragmentViewModel.POPULAR_CATEGORY -> binding.radioGroup.check(R.id.radio_popular)
                SettingsFragmentViewModel.TOP_RATED_CATEGORY -> binding.radioGroup.check(R.id.radio_top_rated)
                SettingsFragmentViewModel.UPCOMING_CATEGORY -> binding.radioGroup.check(R.id.radio_upcoming)
                SettingsFragmentViewModel.NOW_PLAYING_CATEGORY -> binding.radioGroup.check(R.id.radio_now_playing)
            }
        })

        // Слушатель для отправки нового состояния в настройки
        binding.radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radio_popular -> viewModel.putCategoryProperty(SettingsFragmentViewModel.POPULAR_CATEGORY)
                R.id.radio_top_rated -> viewModel.putCategoryProperty(SettingsFragmentViewModel.TOP_RATED_CATEGORY)
                R.id.radio_upcoming -> viewModel.putCategoryProperty(SettingsFragmentViewModel.UPCOMING_CATEGORY)
                R.id.radio_now_playing -> viewModel.putCategoryProperty(SettingsFragmentViewModel.NOW_PLAYING_CATEGORY)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}